package com.prehistoricreborn.advancement;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.genetics.DinoDNA;
import com.prehistoricreborn.genetics.HybridFormulas;
import com.prehistoricreborn.lab.MachineKind;
import com.prehistoricreborn.registry.ModItems;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The advancements vanilla's triggers can't see (data/prehistoricreborn/advancement, made by tools/advancements/gen.py):
 * each has a {@code minecraft:impossible} criterion that this grants from the game code - what comes out of a lab
 * machine, a hatching, an imprint, a snatch. Everything else (crafting, taming, riding, flying, kills, breeding) uses
 * vanilla's triggers in the JSON.
 */
public final class ModAdvancements {
    private ModAdvancements() {}

    /** Grants one criterion of an advancement (no-op on the client, or if a datapack removed it). */
    public static void award(Entity who, String path, String criterion) {
        if (!(who instanceof ServerPlayer p) || p.server == null) return;
        AdvancementHolder h = p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, path));
        if (h != null) p.getAdvancements().award(h, criterion);
    }

    public static void award(Entity who, String path) {
        award(who, path, "done");
    }

    /** Taken out of a lab machine's output slot. */
    public static void onLabOutput(Player player, MachineKind kind, int slot, ItemStack stack) {
        if (!(player instanceof ServerPlayer) || stack.isEmpty()) return;
        DinoDNA dna = DinoDNA.of(stack);
        boolean disc = stack.is(ModItems.STORAGE_DISC.get()) && dna != null;
        switch (kind) {
            case DNA_EXTRACTOR -> { if (disc) award(player, "genetics/extract"); }
            case DNA_SEQUENCER -> { if (disc) award(player, "genetics/sequence"); }
            case DNA_COMBINATOR_HYBRIDIZER -> { if (disc) award(player, slot == 10 ? "genetics/splice" : "genetics/combine"); }
            case EMBRYO_CALCIFICATION_MACHINE -> { if (stack.getItem() instanceof net.minecraft.world.item.BlockItem) award(player, "genetics/calcify"); }
            default -> { }
        }
        if (disc && dna.quality() >= 100) award(player, "genetics/perfect");
    }

    /** A hatchling let out of a Hatched Egg by this player. */
    public static void onHatched(Player player, ResourceLocation species) {
        if (!(player instanceof ServerPlayer)) return;
        award(player, "genetics/hatch");
        award(player, "genetics/hatch_all", species.getPath());
        HybridFormulas.Formula f = HybridFormulas.forResult(species);
        if (f == null) return;
        if (f.tier() == HybridFormulas.Tier.STAGE_2) award(player, "genetics/second_generation");
        if (f.tier() == HybridFormulas.Tier.HYBRID) {
            award(player, "genetics/playing_god");
            award(player, "genetics/hybrid_all", species.getPath());
        }
    }

    /** A young animal bonded with this player (imprinted). */
    public static void onImprint(Player player, boolean raptor) {
        award(player, "taming/imprint");
        if (raptor) award(player, "taming/clever_girl");
    }

    /** A flier snatched this player up. */
    public static void onSnatched(Entity victim) {
        award(victim, "flight/snatched");
    }
}
