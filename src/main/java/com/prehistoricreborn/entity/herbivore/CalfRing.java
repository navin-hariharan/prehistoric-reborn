package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The ceratopsians' DEFENSIVE RING round their calves (musk oxen and bison do it today; the centrosaurine bonebeds -
 * Styracosaurus, Centrosaurus, Pachyrhinosaurus - are the herds it is drawn from): when a predator comes and there are
 * calves about, the adults of the herd form a circle round them, every one facing outward, horns and spikes to the
 * front, and the calves crowd into the middle. The ring holds while the hunter keeps its distance; only the adults
 * nearest a hunter that comes right up to the ring (or that anything in the ring was hurt by) break out and charge it,
 * the rest hold their places.
 *
 * <p>How a species plugs in (see Styracosaurus):
 * <ol>
 *   <li>implement {@link Holder} with a {@code new CalfRing(this)} field;</li>
 *   <li>add {@code new HerbivoreRingGoal(this, ring)} to its goals (priority 3, beside HerbivoreDefendGoal) and call
 *       {@link #tick()} from {@code customServerAiStep};</li>
 *   <li>in {@code onPredatorSpotted} / {@code watch}: {@code if (ring.wants(p)) ring.form(p, ticks)} before / instead of
 *       the herd's usual reaction;</li>
 *   <li>in {@code isHuntable(e)}: {@code return super.isHuntable(e) && !ring.holdsBack(e)} (an adult in the ring only
 *       goes for the hunter once it breaches the ring), and in {@code fleeFrom}: a calf in the ring stays in the middle
 *       ({@link #calfStays}).</li>
 * </ol>
 */
public final class CalfRing {
    /** A herbivore that can stand in a calf ring. */
    public interface Holder {
        CalfRing calfRing();
    }

    private final HerbivoreDinosaur rex;
    @Nullable
    private LivingEntity threat;
    private Vec3 centre = Vec3.ZERO;
    private int ticks;
    private int refresh;
    private final List<HerbivoreDinosaur> members = new ArrayList<>();

    public CalfRing(HerbivoreDinosaur rex) {
        this.rex = rex;
    }

    /** Is the ring standing (it has a hunter to face)? */
    public boolean isHolding() {
        return this.ticks > 0 && this.threat != null && this.threat.isAlive();
    }

    @Nullable
    public LivingEntity getThreat() {
        return this.isHolding() ? this.threat : null;
    }

    public Vec3 getCentre() {
        return this.centre;
    }

    /** Would the herd ring up against this hunter? (an adult with calves of its kind about and at least one more adult) */
    public boolean wants(LivingEntity predator) {
        if (this.rex.isBaby() || this.rex.isLethargic() || !predator.isAlive()) return false;
        if (this.isHolding() && this.threat == predator) return true;
        return !this.rex.calvesNear(20.0D).isEmpty() && this.rex.herdSize(20.0D) >= 2;
    }

    /** Forms the ring round the calves near this adult and calls the herd (adults and calves of its kind) into it. */
    public void form(LivingEntity predator, int ticks) {
        if (this.isHolding() && this.threat == predator) {
            this.ticks = Math.max(this.ticks, ticks);
            return;
        }
        List<HerbivoreDinosaur> calves = this.rex.calvesNear(20.0D);
        if (calves.isEmpty()) return;
        Vec3 c = centroid(calves);
        ModLog.info("{} RINGS UP round {} calves against {}", ModLog.who(this.rex), calves.size(), ModLog.who(predator));
        for (HerbivoreDinosaur h : this.rex.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.rex.getBoundingBox().inflate(24.0D),
                h -> h.isAlive() && this.rex.isSameSpecies(h))) {
            if (h instanceof Holder holder) holder.calfRing().join(predator, c, ticks);
        }
    }

    /** Takes its place in a ring (called on every member, this one included). */
    public void join(LivingEntity predator, Vec3 centre, int ticks) {
        this.threat = predator;
        this.centre = centre;
        this.ticks = Math.max(this.ticks, ticks);
        this.refresh = 0;
    }

    public void end() {
        this.ticks = 0;
        this.threat = null;
        this.members.clear();
    }

    /** Every tick (server): the centre follows the calves; the ring breaks up when the hunter is gone. */
    public void tick() {
        if (this.ticks <= 0) return;
        LivingEntity t = this.threat;
        if (--this.ticks <= 0 || t == null || !t.isAlive() || t.position().distanceToSqr(this.centre) > 44.0D * 44.0D
                || this.rex.isLethargic()) {
            if (t != null && !this.rex.isBaby()) ModLog.info("{} breaks up the ring", ModLog.who(this.rex));
            this.end();
            return;
        }
        if (--this.refresh <= 0) {
            this.refresh = 20;
            List<HerbivoreDinosaur> calves = this.rex.level().getEntitiesOfClass(HerbivoreDinosaur.class,
                    new net.minecraft.world.phys.AABB(this.centre, this.centre).inflate(18.0D),
                    h -> h.isAlive() && h.isBaby() && this.rex.isSameSpecies(h));
            if (calves.isEmpty()) {
                this.end();
                return;
            }
            this.centre = centroid(calves);
            this.members.clear();
            for (HerbivoreDinosaur h : this.rex.level().getEntitiesOfClass(HerbivoreDinosaur.class,
                    new net.minecraft.world.phys.AABB(this.centre, this.centre).inflate(24.0D),
                    h -> h.isAlive() && !h.isBaby() && this.rex.isSameSpecies(h) && h instanceof Holder holder
                            && holder.calfRing().isHolding())) {
                this.members.add(h);
            }
            if (!this.members.contains(this.rex) && !this.rex.isBaby()) this.members.add(this.rex);
        }
    }

    /** The ring's radius: wide enough for the adults to stand shoulder to shoulder round the calves. */
    public double radius() {
        int n = Math.max(2, this.members.size());
        double w = this.rex.getBbWidth() + 0.8D;
        return Math.max(2.5D + this.rex.getBbWidth(), n * w / (2.0D * Math.PI));
    }

    /**
     * Where this adult stands: evenly spaced round the centre, in the order they stand round it now (so nobody has to
     * cross the ring), the first place turned toward the hunter.
     */
    public Vec3 slot() {
        if (this.members.size() < 2) {
            LivingEntity t = this.threat;
            Vec3 dir = t == null ? new Vec3(1, 0, 0) : t.position().subtract(this.centre).multiply(1, 0, 1);
            dir = dir.lengthSqr() < 1.0E-4D ? new Vec3(1, 0, 0) : dir.normalize();
            return this.centre.add(dir.scale(this.radius()));
        }
        List<HerbivoreDinosaur> order = new ArrayList<>(this.members);
        order.sort(Comparator.comparingDouble(this::angleOf));
        int n = order.size();
        int i = Math.max(0, order.indexOf(this.rex));
        double base = this.angleOf(order.get(0));
        double a = base + i * (2.0D * Math.PI / n);
        return this.centre.add(Math.cos(a) * this.radius(), 0.0D, Math.sin(a) * this.radius());
    }

    private double angleOf(HerbivoreDinosaur h) {
        return Math.atan2(h.getZ() - this.centre.z, h.getX() - this.centre.x);
    }

    /** A calf's place: the middle, a little apart from its siblings. */
    public Vec3 calfSpot() {
        double a = (this.rex.getId() * 2.399D) % (2.0D * Math.PI);
        double r = Math.min(1.5D, this.radius() * 0.35D);
        return this.centre.add(Math.cos(a) * r, 0.0D, Math.sin(a) * r);
    }

    /** Has the hunter come right up to the ring (or into it)? */
    public boolean breached(LivingEntity e) {
        double r = this.radius() + 4.0D + e.getBbWidth() * 0.5D;
        return e.position().distanceToSqr(this.centre) < r * r
                || this.rex.getLastHurtByMob() == e && this.rex.tickCount - this.rex.getLastHurtByMobTimestamp() < 100;
    }

    /**
     * Should this adult hold its place in the ring rather than go for {@code e}? Yes while the hunter keeps its
     * distance; once it breaches the ring, only the two members nearest it break out.
     */
    public boolean holdsBack(LivingEntity e) {
        if (!this.isHolding() || e != this.threat || this.rex.isBaby()) return false;
        if (!this.breached(e)) return true;
        int closer = 0;
        double mine = this.rex.distanceToSqr(e);
        for (HerbivoreDinosaur h : this.members) {
            if (h != this.rex && h.isAlive() && h.distanceToSqr(e) < mine) closer++;
        }
        return closer >= 2;
    }

    /** A calf in the ring stays in the middle rather than running - unless the hunter is right on it. */
    public boolean calfStays(LivingEntity predator) {
        return this.isHolding() && this.rex.isBaby() && this.rex.distanceToSqr(predator) > 4.0D * 4.0D;
    }

    private static Vec3 centroid(List<HerbivoreDinosaur> list) {
        double x = 0, y = 0, z = 0;
        for (HerbivoreDinosaur h : list) {
            x += h.getX();
            y += h.getY();
            z += h.getZ();
        }
        int n = Math.max(1, list.size());
        return new Vec3(x / n, y / n, z / n);
    }
}
