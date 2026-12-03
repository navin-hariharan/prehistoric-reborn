package com.prehistoricreborn.compat.jei;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.lab.MachineKind;
import com.prehistoricreborn.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * A JEI category for one job of the genetics lab: inputs on a 3 x 2 grid, the machine's progress bar filling
 * (animated) towards the outputs, and a note underneath (time, quality, what decides the result).
 */
public class LabJeiCategory implements IRecipeCategory<LabJeiRecipe> {
    static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/gui/lab/jei.png");
    static final int WIDTH = 150, HEIGHT = 64;
    private static final int[][] INPUTS = {{4, 4}, {22, 4}, {40, 4}, {4, 24}, {22, 24}, {40, 24}};
    private static final int[][] OUTPUTS = {{112, 6}, {112, 26}};

    private final String id;
    private final RecipeType<LabJeiRecipe> type;
    private final IDrawable icon;
    private final IDrawableStatic panel;
    private final IDrawableStatic slot;
    private final IDrawableAnimated pipe;

    public LabJeiCategory(IGuiHelper gui, String id, RecipeType<LabJeiRecipe> type, MachineKind machine) {
        this.id = id;
        this.type = type;
        this.icon = gui.createDrawableItemStack(new ItemStack(ModItems.machine(machine)));
        this.panel = gui.drawableBuilder(BACKGROUND, 0, 0, WIDTH, HEIGHT).setTextureSize(256, 256).build();
        this.slot = gui.drawableBuilder(BACKGROUND, 0, 64, 18, 18).setTextureSize(256, 256).build();
        IDrawableStatic full = gui.drawableBuilder(BACKGROUND, 44, 64, 24, 16).setTextureSize(256, 256).build();
        this.pipe = gui.createAnimatedDrawable(full, 60, IDrawableAnimated.StartDirection.LEFT, false);
    }

    @Override
    public RecipeType<LabJeiRecipe> getRecipeType() {
        return this.type;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.prehistoricreborn.category." + this.id);
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, LabJeiRecipe recipe, IFocusGroup focuses) {
        for (int i = 0; i < recipe.inputs().size() && i < INPUTS.length; i++) {
            builder.addSlot(RecipeIngredientRole.INPUT, INPUTS[i][0] + 1, INPUTS[i][1] + 1).addItemStacks(recipe.inputs().get(i));
        }
        for (int i = 0; i < recipe.outputs().size() && i < OUTPUTS.length; i++) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUTS[i][0] + 1, OUTPUTS[i][1] + 1).addItemStack(recipe.outputs().get(i));
        }
    }

    @Override
    public void draw(LabJeiRecipe recipe, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
        this.panel.draw(g);
        for (int i = 0; i < recipe.inputs().size() && i < INPUTS.length; i++) this.slot.draw(g, INPUTS[i][0], INPUTS[i][1]);
        for (int i = 0; i < recipe.outputs().size() && i < OUTPUTS.length; i++) this.slot.draw(g, OUTPUTS[i][0], OUTPUTS[i][1]);
        this.pipe.draw(g, 78, 14);
        var font = Minecraft.getInstance().font;
        int y = 46;
        for (FormattedCharSequence line : font.split(recipe.note(), WIDTH - 4)) {
            g.drawString(font, line, 2, y, 0x404040, false);
            y += 9;
        }
    }
}
