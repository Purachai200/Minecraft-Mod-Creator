package com.obsolete.compat.jei;

import com.obsolete.ObsoleteMod;
import com.obsolete.block.ModBlocks;
import com.obsolete.recipe.MechAssemblyRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;

public class MechAssemblyRecipeCategory implements IRecipeCategory<MechAssemblyRecipe> {

    public static final ResourceLocation UID = new ResourceLocation(ObsoleteMod.MODID, "mech_assembly");
    public static final RecipeType<MechAssemblyRecipe> RECIPE_TYPE = new RecipeType<>(UID, MechAssemblyRecipe.class);

    private static final int WIDTH = 148;
    private static final int HEIGHT = 56;

    private final IDrawable background;
    private final IDrawable icon;

    public MechAssemblyRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.MECH_ASSEMBLY_STATION.get()));
    }

    @Override
    public @NotNull RecipeType<MechAssemblyRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("jei.obsolete.mech_assembly");
    }

    @Override
    public @NotNull IDrawable getBackground() {
        return background;
    }

    @Override
    public @NotNull IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull MechAssemblyRecipe recipe, @NotNull IFocusGroup focuses) {
        NonNullList<Ingredient> ingredients = recipe.getIngredients();
        int[][] inputPositions = {{14, 9}, {36, 9}, {14, 31}, {36, 31}};
        for (int i = 0; i < Math.min(ingredients.size(), inputPositions.length); i++) {
            builder.addSlot(RecipeIngredientRole.INPUT, inputPositions[i][0], inputPositions[i][1])
                    .addIngredients(ingredients.get(i));
        }

        var level = Minecraft.getInstance().level;
        ItemStack result = level != null
                ? recipe.getResultItem(level.registryAccess())
                : ItemStack.EMPTY;
        builder.addSlot(RecipeIngredientRole.OUTPUT, 114, 20).addItemStack(result);
    }

    @Override
    public void draw(@NotNull MechAssemblyRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView,
                     @NotNull GuiGraphics guiGraphics, double mouseX, double mouseY) {
        // Dark industrial panel matching MechAssemblyScreen
        guiGraphics.fill(0, 0, WIDTH, HEIGHT, 0xFF22262B);
        guiGraphics.renderOutline(0, 0, WIDTH, HEIGHT, 0xFF4A5560);

        int[][] inputPositions = {{14, 9}, {36, 9}, {14, 31}, {36, 31}};
        for (int[] pos : inputPositions) {
            drawSlotFrame(guiGraphics, pos[0], pos[1], 0xFF2D88C4);
        }
        drawSlotFrame(guiGraphics, 114, 20, 0xFFFFB300);

        // Progress bar + assembly time label
        guiGraphics.fill(64, 24, 100, 32, 0xFF14181B);
        guiGraphics.fill(65, 25, 99, 31, 0xFF00CCAA);

        int seconds = Math.max(1, Math.round(recipe.getAssembleTime() / 20.0F));
        Component timeLabel = Component.translatable("jei.obsolete.assemble_time", seconds);
        var font = Minecraft.getInstance().font;
        int labelX = 82 - font.width(timeLabel) / 2;
        guiGraphics.drawString(font, timeLabel, labelX, 36, 0xFFCCCCCC, false);
    }

    private static void drawSlotFrame(GuiGraphics g, int x, int y, int borderColor) {
        g.fill(x - 1, y - 1, x + 17, y + 17, borderColor);
        g.fill(x, y, x + 16, y + 16, 0xFF14181B);
    }
}
