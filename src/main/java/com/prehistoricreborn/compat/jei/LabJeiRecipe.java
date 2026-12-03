package com.prehistoricreborn.compat.jei;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** One step of the genetics chain as JEI shows it: up to six input slots, up to two outputs, and a note under them. */
public record LabJeiRecipe(List<List<ItemStack>> inputs, List<ItemStack> outputs, Component note) {}
