package com.prehistoricreborn.fabric;

import com.prehistoricreborn.platform.MultipartAnimal;
import com.prehistoricreborn.platform.PartEntityBase;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * Fabric's multipart support (what NeoForge and Forge do for their PartEntity): the multipart animals loaded in each
 * level are tracked (Fabric entity load / unload events), so the level's entity queries can add their body parts
 * (LevelMixin) and the server can find a part by its id when a player hits or uses it (ServerLevelMixin).
 */
public final class MultipartTracker {
    /** Per level, the loaded multipart animals (a copied-on-write array: queries are very frequent, loads rare). */
    private static final Map<Level, MultipartAnimal[]> LOADED = new WeakHashMap<>();

    private MultipartTracker() {}

    public static synchronized void onLoad(Entity entity, Level level) {
        if (!(entity instanceof MultipartAnimal animal)) return;
        MultipartAnimal[] old = LOADED.getOrDefault(level, new MultipartAnimal[0]);
        for (MultipartAnimal a : old) if (a == animal) return;
        MultipartAnimal[] now = java.util.Arrays.copyOf(old, old.length + 1);
        now[old.length] = animal;
        LOADED.put(level, now);
    }

    public static synchronized void onUnload(Entity entity, Level level) {
        if (!(entity instanceof MultipartAnimal animal)) return;
        MultipartAnimal[] old = LOADED.get(level);
        if (old == null) return;
        MultipartAnimal[] now = java.util.Arrays.stream(old).filter(a -> a != animal).toArray(MultipartAnimal[]::new);
        if (now.length == 0) LOADED.remove(level);
        else LOADED.put(level, now);
    }

    @Nullable
    private static synchronized MultipartAnimal[] animals(Level level) {
        return LOADED.get(level);
    }

    /** Slack on the measured reach: a part's offset from the animal changes a little within a tick (head / neck turn). */
    private static final double SLACK = 2.0D;

    /**
     * Could any of this animal's parts be in the box? A test against the animal's current position and how far its
     * parts reach from it (measured once a game tick, plus some slack), so that a query far from it skips its parts
     * without testing each one: every entity query in the level (vanilla's entity pushing alone makes one per living
     * entity per tick) used to test every part of every loaded animal.
     */
    private static boolean mayReach(Level level, MultipartAnimal animal, AABB area) {
        long now = level.getGameTime();
        if (animal.partReachTime != now) {
            animal.partReachTime = now;
            double x = animal.getX(), y = animal.getY(), z = animal.getZ();
            double reach = 0.0D, below = 0.0D, above = 0.0D;
            for (PartEntityBase<?> part : animal.partEntities()) {
                AABB b = part.getBoundingBox();
                reach = Math.max(reach, Math.max(Math.max(Math.abs(b.minX - x), Math.abs(b.maxX - x)),
                        Math.max(Math.abs(b.minZ - z), Math.abs(b.maxZ - z))));
                below = Math.max(below, y - b.minY);
                above = Math.max(above, b.maxY - y);
            }
            animal.partReach = reach + SLACK;
            animal.partBelow = below + SLACK;
            animal.partAbove = above + SLACK;
        }
        double x = animal.getX(), y = animal.getY(), z = animal.getZ(), r = animal.partReach;
        return area.maxX >= x - r && area.minX <= x + r && area.maxZ >= z - r && area.minZ <= z + r
                && area.maxY >= y - animal.partBelow && area.minY <= y + animal.partAbove;
    }

    /** Level#getEntities(Entity, AABB, Predicate): the body parts in the box (vanilla only adds the ender dragon's). */
    public static void addParts(Level level, @Nullable Entity except, AABB area, Predicate<? super Entity> predicate, List<Entity> out) {
        MultipartAnimal[] animals = animals(level);
        if (animals == null) return;
        for (MultipartAnimal animal : animals) {
            if (animal.isRemoved() || !mayReach(level, animal, area)) continue;
            for (PartEntityBase<?> part : animal.partEntities()) {
                if (part != except && part.getBoundingBox().intersects(area) && predicate.test(part) && !out.contains(part)) out.add(part);
            }
        }
    }

    /** Level#getEntities(EntityTypeTest, AABB, Predicate, List, int): the same for typed queries. */
    public static <T extends Entity> void addParts(Level level, EntityTypeTest<Entity, T> test, AABB area, Predicate<? super T> predicate,
                                                   List<? super T> out, int limit) {
        MultipartAnimal[] animals = animals(level);
        if (animals == null) return;
        for (MultipartAnimal animal : animals) {
            if (out.size() >= limit) return;
            if (animal.isRemoved() || !mayReach(level, animal, area)) continue;
            for (PartEntityBase<?> part : animal.partEntities()) {
                if (out.size() >= limit) return;
                if (!part.getBoundingBox().intersects(area)) continue;
                T cast = test.tryCast(part);
                if (cast != null && predicate.test(cast) && !out.contains(cast)) out.add(cast);
            }
        }
    }

    /** A body part by entity id (interaction / attack packets name the part that was hit). */
    @Nullable
    public static Entity findPart(Level level, int id) {
        MultipartAnimal[] animals = animals(level);
        if (animals == null) return null;
        for (MultipartAnimal animal : animals) {
            for (PartEntityBase<?> part : animal.partEntities()) {
                if (part.getId() == id) return part;
            }
        }
        return null;
    }
}
