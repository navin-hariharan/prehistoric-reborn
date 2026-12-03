package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The pack's shared plan on one quarry ("clever girl"): one {@link PackTactics.Board} per quarry and pack (allies of one
 * species hunting the same creature), re-planned four times a second by whichever member ticks first - the roles
 * (driver, flankers, the cut-off ahead, the feint) and when they all go in. Server side only; boards die with their
 * quarry (weak keys) or after a few seconds without a member asking.
 */
public final class PackBlackboard {
    private PackBlackboard() {}

    private static final int INTERVAL = 5;
    private static final Map<LivingEntity, Map<Class<?>, Entry>> BOARDS = new WeakHashMap<>();

    private static final class Entry {
        final PackTactics.Board board = new PackTactics.Board();
        List<PackTactics.Hunter> members = List.of();
        final PursuitPlanner.Track track = new PursuitPlanner.Track();
        long lastAsked;
        final Map<Integer, PackTactics.Role> lastRoles = new HashMap<>();
    }

    /**
     * This hunter's job on {@code quarry}, or null when it hunts it alone (or pack tactics are off). The plan is
     * refreshed here when due.
     */
    @Nullable
    public static PackTactics.Slot slotFor(IndominusRex rex, LivingEntity quarry) {
        if (!IndominusConfig.huntPackTactics() || rex.level().isClientSide() || rex.isBaby()) return null;
        Entry e = entry(rex, quarry);
        long now = rex.level().getGameTime();
        e.lastAsked = now;
        if (e.board.due(now, INTERVAL)) update(e, rex, quarry, now);
        return e.board.size() < 2 ? null : e.board.slot(rex.getId());
    }

    /** The other members (positions as of the last plan), for spacing. Empty when it hunts alone. */
    public static List<PackTactics.Hunter> members(IndominusRex rex, LivingEntity quarry) {
        Map<Class<?>, Entry> m = BOARDS.get(quarry);
        Entry e = m == null ? null : m.get(rex.getClass());
        return e == null ? List.of() : e.members;
    }

    private static Entry entry(IndominusRex rex, LivingEntity quarry) {
        Map<Class<?>, Entry> m = BOARDS.computeIfAbsent(quarry, q -> new HashMap<>());
        long now = rex.level().getGameTime();
        m.values().removeIf(x -> now - x.lastAsked > 200 || now < x.lastAsked);   // stale (the hunt is long over)
        return m.computeIfAbsent(rex.getClass(), c -> new Entry());
    }

    private static void update(Entry e, IndominusRex rex, LivingEntity quarry, long now) {
        List<IndominusRex> pack = rex.level().getEntitiesOfClass(IndominusRex.class, quarry.getBoundingBox().inflate(32.0D),
                r -> r.isAlive() && !r.isBaby() && r.getClass() == rex.getClass() && r.getTarget() == quarry
                        && (r == rex || r.isAlly(rex) || rex.isAlly(r)));
        if (!pack.contains(rex)) pack.add(rex);
        pack.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
        List<PackTactics.Hunter> hs = new ArrayList<>();
        boolean anySees = false;
        for (IndominusRex r : pack) {
            hs.add(new PackTactics.Hunter(r.getId(), r.getX(), r.getZ(), HuntSupport.runSpeed(r, IndominusRex.SPEED_RUN)));
            if (r.isTargetVisible() || r.packSees(quarry)) anySees = true;
            if (hs.size() >= 8) break;
        }
        e.members = hs;
        // the quarry's line: from what the pack has seen (positions they didn't see are not used)
        if (anySees) e.track.update(quarry.getX(), quarry.getZ(), 0.35D);
        else e.track.coast();
        if (!e.track.has()) e.track.update(quarry.getX(), quarry.getZ(), 0.35D);
        double vx = e.track.vx();
        double vz = e.track.vz();
        Vec3 look = quarry.getViewVector(1.0F);
        boolean watchful = quarry instanceof Player;
        float size = rex.sizeScale() / IndominusRex.MODEL_SCALE;
        double reach = 1.0D + 4.0D * size;
        HuntSupport.TerrainView terrain = IndominusConfig.huntCornering() ? new HuntSupport.TerrainView(rex.level(), Mth.floor(quarry.getY())) : null;
        boolean wasConverging = e.board.converging();
        e.board.update(now, hs, new PackTactics.Quarry(e.track.x(), e.track.z(), vx, vz, look.x, look.z, watchful), reach, terrain,
                HuntSupport.feints(rex));
        if (e.board.size() >= 2) {
            if (!wasConverging && e.board.converging()) {
                HuntSupport.log(rex, "pack-go", "{} pack ({}) CLOSES IN on {} from all sides", ModLog.who(rex), hs.size(), ModLog.who(quarry));
            }
            for (PackTactics.Hunter h : hs) {
                PackTactics.Slot s = e.board.slot(h.id());
                if (s == null) continue;
                PackTactics.Role old = e.lastRoles.put(h.id(), s.role());
                if (old != s.role() && s.role() != PackTactics.Role.STRIKE) {
                    HuntSupport.log(rex, "role-" + h.id(), "pack on {}: #{} is now {} (slot {})", ModLog.who(quarry), h.id(), s.role().key,
                            ModLog.pos(new Vec3(s.x(), quarry.getY(), s.z())));
                }
            }
        }
    }
}
