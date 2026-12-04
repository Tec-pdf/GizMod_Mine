package org.gizmod.recipe;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.gizmod.chalk.ChalkVariant;
import org.gizmod.item.ChalkItem;
import org.gizmod.registry.ModItems;

//Craft das variantes e config que mantem durabilidade e encantamentos depois do craft
public class ChalkUpgradeRecipe extends CustomRecipe {
    private record Match(ItemStack chalk, ChalkVariant variant){}

    public ChalkUpgradeRecipe(ResourceLocation id, CraftingBookCategory category){
        super(id, category);
    }

    private Match analyze(CraftingContainer container){
        ItemStack chalk = ItemStack.EMPTY;
        ChalkVariant variant = null;
        for(int i = 0; i < container.getContainerSize(); i++){
            ItemStack stack = container.getItem(i);
            if(stack.isEmpty()) continue;
            if(stack.getItem() instanceof ChalkItem item){
                if(!chalk.isEmpty() || item.getVariant() != ChalkVariant.NORMAL) return null;
                chalk = stack;
            } else {
                ChalkVariant found = ChalkVariant.fromUpgradeItem(stack.getItem());
                if(found == null || variant != null) return null;
                variant = found;
            }
        }
        return(!chalk.isEmpty() && variant != null) ? new Match(chalk, variant) : null;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level){
        return analyze(container) != null;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess){
        Match match = analyze(container);
        if(match == null) return ItemStack.EMPTY;
        ChalkItem base = (ChalkItem) match.chalk().getItem();
        Item resultItem = ModItems.CHALKS.get(base.getColor()).get(match.variant()).get();
        ItemStack result = new ItemStack(resultItem);
        if(match.chalk().hasTag()){
            result.setTag(match.chalk().getTag().copy());
        }
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height){
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer(){
        return ModRecipes.CHALK_UPGRADE.get();
    }
}
