package com.prehistoricreborn.client.guidebook;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientPacketListener;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * The stamp page's progress: which animals the player has hatched (the criteria of the "hatch every species"
 * advancement) and tamed (the criteria of the pet / mount advancements), as far as the client knows them. The server
 * only sends an advancement once the player is near it in the tree, so early on some stamps stay blank even though
 * the animal was hatched. Read by hooking the client's advancement listener for a moment, as the vanilla
 * advancements screen does.
 */
public final class GuideStamps {
    public static final String HATCH_ALL = GuideData.NS + ":genetics/hatch_all";

    /** advancement id -> its completed criteria. */
    private final Map<String, Set<String>> done = new HashMap<>();

    public static GuideStamps read() {
        GuideStamps s = new GuideStamps();
        ClientPacketListener conn = Minecraft.getInstance().getConnection();
        if (conn == null) return s;
        ClientAdvancements adv = conn.getAdvancements();
        //#if MC >= 260100
        //$$ // (26.1: the listener no longer replays the progress; the client keeps it in progress())
        //$$ adv.progress().forEach((holder, progress) -> {
        //$$     Set<String> set = new HashSet<>();
        //$$     for (String c : progress.getCompletedCriteria()) set.add(c);
        //$$     s.done.put(holder.id().toString(), set);
        //$$ });
        //#else
        try {
            adv.setListener(new ClientAdvancements.Listener() {
                @Override
                public void onUpdateAdvancementProgress(AdvancementNode node, AdvancementProgress progress) {
                    Set<String> set = new HashSet<>();
                    for (String c : progress.getCompletedCriteria()) set.add(c);
                    s.done.put(node.holder().id().toString(), set);
                }

                @Override
                public void onSelectedTabChanged(AdvancementHolder holder) {}

                @Override
                public void onAddAdvancementRoot(AdvancementNode node) {}

                @Override
                public void onRemoveAdvancementRoot(AdvancementNode node) {}

                @Override
                public void onAddAdvancementTask(AdvancementNode node) {}

                @Override
                public void onRemoveAdvancementTask(AdvancementNode node) {}

                @Override
                public void onAdvancementsCleared() {}
            });
        } finally {
            adv.setListener(null);
        }
        //#endif
        return s;
    }

    public boolean hatched(String animal) {
        return this.done.getOrDefault(HATCH_ALL, Set.of()).contains(animal);
    }

    public boolean tamed(String advancement, String animal) {
        return advancement != null && this.done.getOrDefault(advancement, Set.of()).contains(animal);
    }

    /** Is the hatch advancement known to the client at all (else every hatch stamp is "not yet recorded")? */
    public boolean knowsHatching() {
        return this.done.containsKey(HATCH_ALL);
    }
}
