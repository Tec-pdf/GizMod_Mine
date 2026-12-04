package org.gizmod.menu;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.gizmod.item.ChalkItem;

public class ChalkSlot extends Slot {
    public ChalkSlot(Container container, int index, int x, int y){
        super(container, index, x, y);
    }

    @Override
    public boolean mayPlace(ItemStack stack){
        if(!(stack.getItem() instanceof ChalkItem)) return false;
        for(int i = 0; i < container.getContainerSize(); i++){
            if(i != getContainerSlot() && container.getItem(i).getItem() == stack.getItem()){
                return false; //Diz que já existe um giz igual em outro espaço
            }
        }

        return true;
    }

    @Override
    public int getMaxStackSize(){
        return 1;
    }
}
