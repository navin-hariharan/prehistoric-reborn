package com.prehistoricreborn.item.lab;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Base of the genetics-lab items. Tooltips come from the lang file:
 * <ul>
 *   <li>{@code tooltip.prehistoricreborn.<item>} (+ {@code .2}, {@code .3}) - the short summary, always shown;</li>
 *   <li>{@code tooltip.prehistoricreborn.<item>.details.1} ... {@code .12} - step-by-step instructions, shown while
 *       Shift is held (a "Hold Shift" hint otherwise).</li>
 * </ul>
 * The same detail lines feed the JEI information pages. The genetic values of an item that carries them are added by
 * the client tooltip hook (client.lab.LabClientEvents).
 */
public class LabItem extends Item {
    /** Is Shift held? Set by the client (Screen::hasShiftDown); always false on a server. */
    public static BooleanSupplier shiftDown = () -> false;
    public static final int MAX_DETAIL_LINES = 12;

    public LabItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        addUsage(stack, lines);
    }

    public static String key(ItemStack stack) {
        return "tooltip." + BuiltInRegistries.ITEM.getKey(stack.getItem()).toLanguageKey();
    }

    public static void addUsage(ItemStack stack, List<Component> lines) {
        String key = key(stack);
        Language lang = Language.getInstance();
        if (lang.has(key)) lines.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
        for (int i = 2; i <= 3; i++) {
            if (lang.has(key + "." + i)) lines.add(Component.translatable(key + "." + i).withStyle(ChatFormatting.GRAY));
        }
        List<Component> details = details(stack);
        if (details.isEmpty()) return;
        if (shiftDown.getAsBoolean()) {
            lines.addAll(details);
        } else {
            lines.add(Component.translatable("tooltip.prehistoricreborn.hold_shift").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }

    /** The item's instruction lines (empty if it has none). */
    public static List<Component> details(ItemStack stack) {
        String key = key(stack) + ".details.";
        Language lang = Language.getInstance();
        List<Component> out = new ArrayList<>();
        for (int i = 1; i <= MAX_DETAIL_LINES; i++) {
            if (!lang.has(key + i)) break;
            out.add(Component.translatable(key + i).withStyle(i == 1 ? ChatFormatting.GOLD : ChatFormatting.WHITE));
        }
        return out;
    }
}
