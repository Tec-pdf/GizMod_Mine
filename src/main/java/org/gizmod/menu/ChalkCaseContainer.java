package org.gizmod.menu;

import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import org.gizmod.item.ChalkCaseItem;

//Inventário do estojo
public class ChalkCaseContainer extends SimpleContainer {
    private final ItemStack caseStack;
    private boolean loaded = false; //Evita gravações enquanto carregando

    public ChalkCaseContainer(ItemStack caseStack, int size){
        super(size);
        this.caseStack = caseStack;
        NonNullList<ItemStack> items = ChalkCaseItem.loadItems(caseStack, size);
        for(int i = 0; i < size; i++){
            setItem(i, items.get(i));
        }

        this.loaded = true;
    }

    @Override
    public void setChanged(){
        super.setChanged();
        if(loaded){
            NonNullList<ItemStack> list = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
            for(int i = 0; i < list.size(); i++){
                list.set(i, getItem(i));
            }

            ChalkCaseItem.saveItems(caseStack, list);
        }
    }
}
