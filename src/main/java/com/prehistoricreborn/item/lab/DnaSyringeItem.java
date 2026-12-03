package com.prehistoricreborn.item.lab;

import com.prehistoricreborn.genetics.DinoDNA;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModItems;
import com.prehistoricreborn.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * DNA Extraction Syringe: used on a living creature (any mob, vanilla or modded; not players) with an Empty Test Tube
 * in the inventory, it draws a Blood Sample into the tube. Reusable: it loses one point of durability per sample, with
 * a one second cooldown. A sample from one of the mod's animals carries that animal's genetic code; any other
 * creature's gets a fresh code. (Quality is rolled later, when the tissue is sequenced.)
 */
public class DnaSyringeItem extends LabItem implements EntityTool {
    public DnaSyringeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOnCreature(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof Player || !target.isAlive()) return InteractionResult.PASS;
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResult.FAIL;
        if (player.level().isClientSide) return InteractionResult.SUCCESS;
        ResourceLocation species = DinoDNA.idOf(target);
        if (species == null) return InteractionResult.PASS;
        int tubeSlot = findTube(player.getInventory());
        if (tubeSlot < 0 && !player.getAbilities().instabuild) {
            player.displayClientMessage(Component.translatable("message.prehistoricreborn.syringe.no_tube").withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }
        String code = target instanceof IndominusRex rex && rex.getGenes() != null ? rex.getGenes().code()
                : DinoDNA.randomCode(player.getRandom());
        ItemStack sample = DinoDNA.put(new ItemStack(ModItems.BLOOD_SAMPLE.get()), DinoDNA.sample(species, code));
        if (tubeSlot >= 0) player.getInventory().getItem(tubeSlot).shrink(1);
        if (!player.getInventory().add(sample)) player.drop(sample, false);
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        player.getCooldowns().addCooldown(this, 20);
        player.level().playSound(null, target.blockPosition(), ModSounds.LAB_SYRINGE.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
        player.displayClientMessage(Component.translatable("message.prehistoricreborn.syringe.sampled", DinoDNA.name(species))
                .withStyle(ChatFormatting.GREEN), true);
        return InteractionResult.CONSUME;
    }

    private static int findTube(Inventory inventory) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).is(ModItems.EMPTY_TEST_TUBE.get())) return i;
        }
        return -1;
    }
}
