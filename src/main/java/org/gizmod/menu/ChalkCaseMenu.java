package org.gizmod.menu;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.FriendlyByteBuf;
import org.gizmod.ChalkConfig;
import org.gizmod.item.ChalkItem;
import org.gizmod.item.ChalkCaseItem;
import org.gizmod.registry.ModItems;
import org.gizmod.registry.ModMenus;

public class ChalkCaseMenu extends AbstractContainerMenu {
    private final ItemStack caseStack;
    private final InteractionHand hand;
    private final ChalkCaseContainer container;
    private final int caseSlots;
    private final int lockedSlot; //Espaço do menu com o estojo

    //Construtor do client
    public ChalkCaseMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, buf.readEnum(InteractionHand.class));
    }

    //Construtor do server
    public ChalkCaseMenu(int id, Inventory inventory, InteractionHand hand) {
        super(ModMenus.CHALK_CASE.get(), id);
        this.hand = hand;
        this.caseStack = inventory.player.getItemInHand(hand);
        boolean isCase = caseStack.getItem() instanceof ChalkCaseItem;
        this.caseSlots = isCase ? ((ChalkCaseItem) caseStack.getItem()).getSlots()
                : ChalkConfig.CASE_SLOTS_COPPER;

        ItemStack backing = isCase ? caseStack : new ItemStack(ModItems.CHALK_CASE_COPPER.get());
        this.container = new ChalkCaseContainer(backing, caseSlots);

        this.lockedSlot = hand == InteractionHand.MAIN_HAND ? caseSlots + 27 + inventory.selected
                : Integer.MIN_VALUE;

        //Espaços do estojo (duas linhas, centralizadas)
        int columns = caseSlots / 2;
        int startX = 89 - columns * 9;
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < columns; col++) {
                addSlot(new ChalkSlot(container, col + row * columns, startX + col * 18, 18
                        + row * 18));
            }
        }

        //Inventário do jogador
        int invY = 68;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, invY + row * 18));
            }
        }

        //Barra rápida do jogador
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, invY + 58));
        }
    }

    public int getCaseSlots() {
        return caseSlots;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size() || index == lockedSlot) {
            return ItemStack.EMPTY;
        }

        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved;

        if (index < caseSlots) {
            moved = moveItemStackTo(stack, caseSlots, slots.size(), true);
        } else if (stack.getItem() instanceof ChalkItem) {
            moved = moveItemStackTo(stack, 0, caseSlots, false);
        } else {
            return ItemStack.EMPTY;
        }

        if (!moved) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, stack);
        return original;
    }

    //Fecha o menu do estojo ao sair da mão
    @Override
    public boolean stillValid(Player player) {
        return player.getItemInHand(hand) == caseStack;
    }
}
