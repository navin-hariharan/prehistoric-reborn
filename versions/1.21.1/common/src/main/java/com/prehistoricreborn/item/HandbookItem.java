package com.prehistoricreborn.item;

import com.prehistoricreborn.platform.Services;
import com.prehistoricreborn.platform.event.CommonEvents;
import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * The Paleontologist's Handbook: a field guide to every animal in the mod. Use it to read it (client screen,
 * client.HandbookScreen). Every player gets one the first time they join a world (config [handbook]
 * giveHandbookOnFirstJoin); it is also craftable (Book + Egg + Bone).
 */
public class HandbookItem extends Item {
    /** Opens the book (set by the client; nothing on a dedicated server). */
    public static Runnable openScreen = () -> {};

    /** Persistent player flag: the free handbook has been handed out (survives death). */
    private static final String HANDBOOK_GIVEN = "prehistoricreborn:handbook_given";

    public HandbookItem(Properties properties) {
        super(properties);
    }

    /** Game-bus hook: the handbook on first join. */
    public static void register() {
        CommonEvents.PLAYER_LOGIN.register(HandbookItem::onLogin);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            openScreen.run();
        } else {
            level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.prehistoricreborn.paleontologists_handbook").withStyle(ChatFormatting.GRAY));
    }

    private static void onLogin(ServerPlayer player) {
        if (!IndominusConfig.giveHandbookOnFirstJoin()) return;
        // kept through death (NeoForge / Forge: the player's persisted NBT, as in earlier versions; Fabric: a data attachment)
        CompoundTag persisted = Services.PLATFORM.getPersistedData(player);
        if (persisted.getBoolean(HANDBOOK_GIVEN)) return;
        persisted.putBoolean(HANDBOOK_GIVEN, true);
        Services.PLATFORM.setPersistedData(player, persisted);
        ItemStack book = new ItemStack(ModItems.HANDBOOK.get());
        if (!player.getInventory().add(book)) player.drop(book, false);
        player.displayClientMessage(Component.translatable("message.prehistoricreborn.handbook.given").withStyle(ChatFormatting.GOLD), false);
    }
}
