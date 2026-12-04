package org.gizmod.item;

import org.gizmod.menu.ChalkCaseMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.ContainerHelper;
import net.minecraftforge.network.NetworkHooks;

import java.util.List;

public class ChalkCaseItem extends Item {
    private final int slots;

    public ChalkCaseItem(int slots) {
        super(new Item.Properties().stacksTo(1));
        this.slots = slots;
    }

    public int getSlots() {
        return slots;
    }

    //Conteúdo guardado na tag do item

    public static NonNullList<ItemStack> loadItems(ItemStack caseStack, int size) {
        NonNullList<ItemStack> items = NonNullList.withSize(size, ItemStack.EMPTY);
        CompoundTag tag = caseStack.getTag();
        if (tag != null) {
            ContainerHelper.loadAllItems(tag, items);
        }
        return items;
    }

    public static void saveItems(ItemStack caseStack, NonNullList<ItemStack> items) {
        ContainerHelper.saveAllItems(caseStack.getOrCreateTag(), items);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        if (player.isShiftKeyDown()) {
            //Com shift pressionado abre o estojo para guardar ou retirar gizes
            openStorage(context.getLevel(), player, context.getHand());
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        //Sem shift abre a tela de desenho com as cores do estojo
        return ChalkItem.tryOpenDrawScreen(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player,
                                                  InteractionHand hand) {
        //Botão direito no ar abre o estojo
        openStorage(level, player, hand);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    private void openStorage(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            ItemStack stack = serverPlayer.getItemInHand(hand);
            //todo criar a classe ChalkCaseMenu antes de abrir o inventário do estojo
            NetworkHooks.openScreen(
                    serverPlayer,
                    new SimpleMenuProvider((id, inv, p) -> new ChalkCaseMenu(id, inv, hand),
                            stack.getHoverName()),
                    buf -> buf.writeEnum(hand));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        int stored = 0;
        for (ItemStack s : loadItems(stack, slots)) {
            if (!s.isEmpty()) stored++;
        }
        tooltip.add(Component.translatable("tooltip.gizmod.case_slots", stored,
                slots).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.gizmod.case_hint")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
