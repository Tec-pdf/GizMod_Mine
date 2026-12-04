package org.gizmod.client;

import org.gizmod.item.ChalkPalette;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;

//Ponte chamada pelos itens via DistExecutor ao clicar num bloco com giz ou estojo
public final class ChalkClientHooks {
    private ChalkClientHooks() {}

    public static void openDrawScreen(BlockPos pos, Direction face, InteractionHand hand) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        ChalkPalette palette = new ChalkPalette(mc.player.getItemInHand(hand));
        if (palette.isEmpty()) {
            mc.player.displayClientMessage(Component.translatable("message.gizmod.no_chalk"), true);
            return;
        }
        mc.setScreen(new ChalkDrawScreen(pos, face, hand, palette));
    }
}
