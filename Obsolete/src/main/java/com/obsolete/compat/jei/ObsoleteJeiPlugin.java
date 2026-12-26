package com.obsolete.compat.jei;

import com.obsolete.ObsoleteMod;
import com.obsolete.block.ModBlocks;
import com.obsolete.client.gui.MechAssemblyScreen;
import com.obsolete.recipe.MechAssemblyRecipe;
import com.obsolete.recipe.ModRecipeTypes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@JeiPlugin
public class ObsoleteJeiPlugin implements IModPlugin {

    private static final ResourceLocation PLUGIN_UID = new ResourceLocation(ObsoleteMod.MODID, "jei_plugin");

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(@NotNull IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new MechAssemblyRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        List<MechAssemblyRecipe> recipes = level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.MECH_ASSEMBLY.get());
        registration.addRecipes(MechAssemblyRecipeCategory.RECIPE_TYPE, recipes);
    }

    @Override
    public void registerRecipeCatalysts(@NotNull IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MECH_ASSEMBLY_STATION.get()), MechAssemblyRecipeCategory.RECIPE_TYPE);
    }

    @Override
    public void registerGuiHandlers(@NotNull IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(MechAssemblyScreen.class, 88, 39, 26, 10, MechAssemblyRecipeCategory.RECIPE_TYPE);
    }
}
