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

    /** Level#getEntities(Entity, AABB, Predicate): the body parts in the box (vanilla only adds the ender dragon's). */
    public static void addParts(Level level, @Nullable Entity except, AABB area, Predicate<? super Entity> predicate, List<Entity> out) {
        MultipartAnimal[] animals = animals(level);
        if (animals == null) return;
        for (MultipartAnimal animal : animals) {
            if (animal.isRemoved()) continue;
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
            if (animal.isRemoved()) continue;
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
