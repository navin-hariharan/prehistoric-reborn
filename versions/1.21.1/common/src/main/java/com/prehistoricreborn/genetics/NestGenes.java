package com.prehistoricreborn.genetics;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * The parents' genes of every egg laid by breeding, kept per dimension until it hatches (egg blocks carry no data of
 * their own). An egg with no entry (placed by a player, or from before this existed) hatches with fresh genes.
 */
public class NestGenes extends SavedData {
    private static final String NAME = "prehistoricreborn_nest_genes";
    private final Map<Long, DinosaurGenes[]> parents = new HashMap<>();

    public static NestGenes get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(NestGenes::new, NestGenes::load, null), NAME);
    }

    public void put(BlockPos pos, DinosaurGenes a, DinosaurGenes b) {
        this.parents.put(pos.asLong(), new DinosaurGenes[]{a, b});
        this.setDirty();
    }

    @Nullable
    public DinosaurGenes[] take(BlockPos pos) {
        DinosaurGenes[] p = this.parents.remove(pos.asLong());
        if (p != null) this.setDirty();
        return p;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        this.parents.forEach((pos, p) -> {
            CompoundTag e = new CompoundTag();
            e.putLong("Pos", pos);
            e.put("A", p[0].save());
            e.put("B", p[1].save());
            list.add(e);
        });
        tag.put("Nests", list);
        return tag;
    }

    private static NestGenes load(CompoundTag tag, HolderLookup.Provider registries) {
        NestGenes n = new NestGenes();
        for (Tag t : tag.getList("Nests", Tag.TAG_COMPOUND)) {
            CompoundTag e = (CompoundTag) t;
            n.parents.put(e.getLong("Pos"), new DinosaurGenes[]{DinosaurGenes.load(e.getCompound("A")), DinosaurGenes.load(e.getCompound("B"))});
        }
        return n;
    }
}
