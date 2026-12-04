package org.gizmod.recipe;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.gizmod.Gizmod;

public final class ModRecipes {

    //Registra os serializers no deferredregister
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Gizmod.MODID);

    public static final RegistryObject<RecipeSerializer<ChalkCraftRecipe>> CHALK_CRAFT =
            SERIALIZERS.register("chalk_craft", () ->
                    new SimpleCraftingRecipeSerializer<>(ChalkCraftRecipe::new));

    public static final RegistryObject<RecipeSerializer<ChalkUpgradeRecipe>> CHALK_UPGRADE =
            SERIALIZERS.register("chalk_upgrade", () ->
                    new SimpleCraftingRecipeSerializer<>(ChalkUpgradeRecipe::new));

    private ModRecipes(){}
}
