package org.gizmod.item;

import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class ChalkPalette {
    public record Entry(ItemStack stack, ChalkItem chalk){}

    private final ItemStack holder;
    private final NonNullList<ItemStack> caseItems;
    private final List<Entry> entries = new ArrayList<>();

    public ChalkPalette(ItemStack held){
        this.holder = held;
        if(held.getItem() instanceof ChalkItem chalk){
            this.caseItems = null;
            entries.add(new Entry(held, chalk));
        } else if(held.getItem() instanceof ChalkCaseItem caseItem){
            this.caseItems = ChalkCaseItem.loadItems(held, caseItem.getSlots());
            for(ItemStack stack : caseItems){
                if(stack.getItem() instanceof ChalkItem chalk){
                    entries.add(new Entry(stack, chalk));
                }
            }
        } else {
            this.caseItems = null;
        }
    }

    public boolean isEmpty(){
        return entries.isEmpty();
    }

    public int size(){
        return entries.size();
    }

    public List<Entry> entries(){
        return entries;
    }

    //Gasta durabilidade do giz no servidor, .index, true = giz quebrado
    public boolean damage(int index, int amount, ServerPlayer player){
        ItemStack stack = entries.get(index).stack();
        boolean[] broke = {false};
        stack.hurtAndBreak(amount, player, p -> broke[0] = true);
        if(caseItems != null){
            ChalkCaseItem.saveItems(holder, caseItems);
        }

        return broke[0];
    }
}
