package com.prehistoricreborn.item.lab;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.genetics.DinoDNA;
import com.prehistoricreborn.genetics.DinosaurGenes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Hatched Egg (ported from the original HatchedEggItem): what the Incubator makes. Used on a block it lets the hatchling out on top
 * of it: a baby of the egg's species, with the egg's genetic code and DNA quality, fresh size / damage / health /
 * speed genes and the sex the incubator's temperature decided. Lab-grown or not, every hatchling is wild: nobody owns
 * it (an Oviraptor can still be tamed afterwards, with eggs, like any wild one).
 */
public class HatchedEggItem extends LabItem {
    public HatchedEggItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        DinoDNA dna = DinoDNA.of(stack);
        Player player = context.getPlayer();
        if (dna == null) return InteractionResult.FAIL;
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(dna.species()).orElse(null);
        if (type == null) return InteractionResult.FAIL;
        Entity entity = type.create(server);
        if (entity == null) return InteractionResult.FAIL;
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        entity.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, context.getRotation() + 180.0F, 0.0F);
        if (entity instanceof IndominusRex baby) {
            baby.finalizeSpawn(server, server.getCurrentDifficultyAt(pos), MobSpawnType.SPAWN_EGG, null);
            baby.setAge(-24000);
            baby.setGenes(DinosaurGenes.create(server.getRandom(), dna.code(), Math.max(0, dna.quality())));
            if (dna.sex() != DinoDNA.SEX_UNKNOWN) baby.setSexFromGenes(dna.sex() == DinoDNA.SEX_MALE);
            baby.setPersistenceRequired();
            // a Velociraptor imprints on the one who lets it out: its trainer (the others hatch wild, nobody's)
            if (baby instanceof com.prehistoricreborn.entity.Velociraptor raptor && player != null) raptor.imprintOn(player);
            // a Pteranodon hatchling bonds with the one who lets it out: tamed, theirs
            if (baby instanceof com.prehistoricreborn.entity.Pteranodon ptero && player != null) ptero.imprintOn(player);
            // a herbivore calf imprints on them too (a friend it follows about - see HerbivoreDinosaur)
            if (baby instanceof com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur calf && player != null) calf.imprintOn(player);
            // the Utahraptor chick and the big pterosaurs bond with them too (as from a nest egg)
            if (baby instanceof com.prehistoricreborn.entity.Utahraptor utah && player != null) utah.imprintOn(player);
            if (baby instanceof com.prehistoricreborn.entity.mount.TamedFlier flier && player != null) flier.taming().imprintOn(player);
            if (baby instanceof com.prehistoricreborn.entity.Pterodactylus ptero && player != null) ptero.imprintOn(player);   // (the shoulder pet)
            if (baby instanceof com.prehistoricreborn.entity.mount.SeaMount sea && player != null) sea.seaTaming().imprintOn(player);   // (the sea mounts)
        }
        server.addFreshEntity(entity);
        if (player != null) com.prehistoricreborn.advancement.ModAdvancements.onHatched(player, dna.species());
        if (player == null || !player.getAbilities().instabuild) stack.shrink(1);
        return InteractionResult.CONSUME;
    }
}
