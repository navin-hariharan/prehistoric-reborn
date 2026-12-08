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

    //#if MC >= 12105
    //$$ /** 1.21.5: saved data is described by its type (id, factory, codec). */
    //$$ private static final net.minecraft.world.level.saveddata.SavedDataType<NestGenes> TYPE = new net.minecraft.world.level.saveddata.SavedDataType<>(
    //#if MC >= 260100
    //$$         net.minecraft.resources.Identifier.withDefaultNamespace(NAME),
    //#else
    //$$         NAME,
    //#endif
    //$$         NestGenes::new, CompoundTag.CODEC.xmap(t -> load(t, null), n -> n.save(new CompoundTag(), null)), null);
    //#endif

    public static NestGenes get(ServerLevel level) {
        //#if MC >= 12105
        //$$ return level.getDataStorage().computeIfAbsent(TYPE);
        //#elseif MC >= 12002
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(NestGenes::new, NestGenes::load, null), NAME);
        //#else
        //$$ return level.getDataStorage().computeIfAbsent(t -> NestGenes.load(t, null), NestGenes::new, NAME);
        //#endif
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

    //#if MC < 12105
    @Override
    //#endif
    //#if MC >= 12005
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
    //#else
    //$$ public CompoundTag save(CompoundTag tag) {
    //#endif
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
