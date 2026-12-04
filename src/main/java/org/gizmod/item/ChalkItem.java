package org.gizmod.item;

import org.gizmod.ChalkConfig;
import org.gizmod.chalk.ChalkSessions;
import org.gizmod.chalk.ChalkVariant;
import org.gizmod.client.ChalkClientHooks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import java.util.List;

public class ChalkItem extends Item {
    private final DyeColor color;
    private final ChalkVariant variant;

    public ChalkItem(DyeColor color, ChalkVariant variant) {
        //A propriedade durability torna o item danificável com pilha máxima de 1
        super(new Item.Properties().durability(ChalkConfig.CHALK_DURABILITY));
        this.color = color;
        this.variant = variant;
    }

    public DyeColor getColor() {
        return color;
    }

    public ChalkVariant getVariant() {
        return variant;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return tryOpenDrawScreen(context);
    }

    //Compartilhado com o estojo: abre a tela de desenho no cliente
    public static InteractionResult tryOpenDrawScreen(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        InteractionHand hand = context.getHand();

        if (!level.getBlockState(pos).isFaceSturdy(level, pos, face)) {
            return InteractionResult.PASS; //Só desenha em faces inteiras
        }
        if (level.isClientSide) {
            //O DistExecutor evita carregar classes de cliente no servidor dedicado
            //todo criar a classe ChalkClientHooks antes de abrir a tela de desenho
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    ChalkClientHooks.openDrawScreen(pos, face, hand));
        } else if (context.getPlayer() instanceof ServerPlayer serverPlayer) {
            //O servidor registra o clique em ChalkSessions para aceitar o desenho depois
            ChalkSessions.open(serverPlayer, pos, face, hand);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    //Encantamentos e reparo

    //Valor maior que 0 libera a mesa de encantamento
    @Override
    public int getEnchantmentValue() {
        return 10;
    }

    //Repara o giz na bigorna com bola de argila
    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(Items.CLAY_BALL);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        if (variant != ChalkVariant.NORMAL) {
            tooltip.add(Component.translatable("tooltip.gizmod.variant."
                            + variant.getSerializedName())
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
