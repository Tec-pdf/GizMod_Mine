package org.gizmod.client;

import org.gizmod.Gizmod;
import org.gizmod.chalk.ChalkClientCache;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Gizmod.MODID, value = Dist.CLIENT, bus =
        Mod.EventBusSubscriber.Bus.FORGE)
public final class ChalkClientEvents {
    private ChalkClientEvents() {}

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ChalkClientCache.clear();
    }

    //Troca de dimensão ou saída do mundo descarrega o mundo antigo do cliente
    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            ChalkClientCache.clear();
        }
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            ChalkClientCache.clearChunk(event.getChunk().getPos().toLong());
        }
    }
}
