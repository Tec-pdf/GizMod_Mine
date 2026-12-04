package org.gizmod.recipe;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.gizmod.chalk.ChalkVariant;
import org.gizmod.registry.ModItems;

//Receita, corante + bonemeal + clay
public class ChalkCraftRecipe extends CustomRecipe {
    public ChalkCraftRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    private DyeColor analyze(CraftingContainer container){
        DyeColor color = null;
        boolean bone = false;
        boolean clay = false;
        for(int i = 0; i < container.getContainerSize(); i++){
            ItemStack stack = container.getItem(i);
            if(stack.isEmpty()) continue;
            if(stack.getItem() instanceof DyeItem dye){
                if(color != null) return null;
                color = dye.getDyeColor();
            } else if(stack.is(Items.BONE_MEAL)){
                if(bone) return null;
                bone = true;
            } else if(stack.is(Items.CLAY_BALL)){
                if(clay) return null;
                clay = true;
            } else {
                return null;
            }
        }
        return(color != null && bone && clay) ? color : null;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level){
        return analyze(container) != null;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess){
        DyeColor color = analyze(container);
        if(color == null) return ItemStack.EMPTY;
        return new ItemStack(ModItems.CHALKS.get(color).get(ChalkVariant.NORMAL).get());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height){
        return width * height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer(){
        return ModRecipes.CHALK_CRAFT.get();
    }
}