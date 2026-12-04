package org.gizmod.event;

import org.gizmod.Gizmod;
import org.gizmod.chalk.ChalkActions;
import org.gizmod.chalk.ChalkClientCache;
import org.gizmod.chalk.ChalkSavedData;
import org.gizmod.chalk.ChalkSessions;
import org.gizmod.chalk.FaceKey;
import org.gizmod.network.ChalkNetwork;
import org.gizmod.network.FaceSyncPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.ChunkWatchEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = Gizmod.MODID)
public final class ChalkEvents {
    private ChalkEvents() {}

    //Tick de cada dimensão no servidor: água, validade dos temporários e blocos removidos
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.level instanceof ServerLevel serverLevel) {
            ChalkSavedData.of(serverLevel).tick(serverLevel);
        }
    }

    //Envia os desenhos do chunk em lotes quando o jogador passa a enxergá-lo
    @SubscribeEvent
    public static void onChunkWatch(ChunkWatchEvent.Watch event) {
        List<FaceSyncPacket.Entry> entries =
                ChalkSavedData.of(event.getLevel()).entriesInChunk(event.getPos());
        long chunk = event.getPos().toLong();
        for (int from = 0; from < entries.size(); from += FaceSyncPacket.BATCH_SIZE) {
            int to = Math.min(entries.size(), from + FaceSyncPacket.BATCH_SIZE);
            List<FaceSyncPacket.Entry> batch = new ArrayList<>(entries.subList(from, to));
            ChalkNetwork.CHANNEL.send(
                    PacketDistributor.PLAYER.with(event::getPlayer),
                    FaceSyncPacket.forChunk(chunk, from == 0, batch));
        }
    }

    //Descarta as sessões de desenho de quem saiu do servidor
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        ChalkSessions.forget(event.getEntity().getUUID());
    }

    //Limpa as sessões ao parar o servidor para nada vazar para outro mundo
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ChalkSessions.forgetAll();
    }

    //Esponja molhada com botão direito em um desenho apaga a face
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getItemStack().is(Items.WET_SPONGE)) return;
        //Com shift pressionado a esponja é colocada normalmente
        if (event.getEntity().isShiftKeyDown()) return;

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        Direction face = event.getFace();
        if (face == null) return;
        FaceKey key = FaceKey.of(pos, face);

        boolean hasDrawing;
        if (level.isClientSide) {
            hasDrawing = ChalkClientCache.get(key) != null;
        } else {
            hasDrawing = level instanceof ServerLevel serverLevel
                    && ChalkSavedData.of(serverLevel).get(key) != null;
        }
        if (!hasDrawing) return;

        if (level instanceof ServerLevel serverLevel) {
            Player player = event.getEntity();
            //Sem permissão o jogo segue o fluxo normal
            if (!player.getAbilities().mayBuild || !serverLevel.mayInteract(player, pos)) return;

            ChalkActions.eraseFace(serverLevel, pos, face);
            serverLevel.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 0.4F,
                    1.5F);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }
}
