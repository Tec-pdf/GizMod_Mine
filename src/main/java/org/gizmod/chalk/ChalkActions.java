package org.gizmod.chalk;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.gizmod.ChalkConfig;
import org.gizmod.item.ChalkItem;
import org.gizmod.item.ChalkPalette;
import org.gizmod.network.ChalkNetwork;
import org.gizmod.network.DrawPacket;

public class ChalkActions {
    private ChalkActions(){}

    public static void applyDrawing(ServerPlayer player, DrawPacket msg){
        ServerLevel level = player.serverLevel();
        BlockPos pos = msg.pos();
        Direction dir = msg.face();

        //Valida o formato do packet
        int count = msg.pixels().length;
        if(count == 0 || count != msg.palette().length) return;

        if(!ChalkSessions.consume(player, pos, dir, msg.hand())){
            player.displayClientMessage(Component.translatable("message.gizmod.draw_rejected"),
                    true);
            return;
        }

        //Aplica as regras do player e do mundo
        if(!player.getAbilities().mayBuild) return; //Nega uso modo aventura e spec
        if(!level.hasChunkAt(pos)) return; //Não carrega chunks
        double maxDist = ChalkConfig.MAX_DRAW_DISTANCE;
        if(player.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) > maxDist * maxDist) return;

        //Respeita protected spawn e limite do mundo
        if(!level.mayInteract(player, pos)) return;
        if(!level.getBlockState(pos).isFaceSturdy(level, pos, dir)) return;

        //Lê a cor do attribute do ITEM
        ChalkPalette palette = new ChalkPalette(player.getItemInHand(msg.hand()));
        if(palette.isEmpty()) return;

        //Aplica o limite de quantidade de desenhos
        FaceKey key = FaceKey.of(pos, dir);
        ChalkSavedData data = ChalkSavedData.of(level);
        if(data.get(key) == null && (data.faceCount() >= ChalkConfig.MAX_FACES_PER_LEVEL
                || data.faceCountInChunk(key.chunk()) >= ChalkConfig.MAX_FACES_PER_CHUNK)){
            player.displayClientMessage(Component.translatable("message.gizmod.limit_reached"),
                    true);
            return;
        }

        //Calculo giz_durability x pixel
        boolean creative = player.getAbilities().instabuild;
        int[] budget = new int[palette.size()];
        for(int i = 0; i < budget.length; i++){
            ItemStack stack = palette.entries().get(i).stack();
            long durabilityLeft = stack.getMaxDamage() - stack.getDamageValue();
            long left = durabilityLeft * ChalkConfig.PIXELS_PER_DAMAGE;
            budget[i] = creative ? Integer.MAX_VALUE : (int) Math.min(Integer.MAX_VALUE,
                    Math.max(0L, left));
        }

        //Aplica os pixels na face do bloco
        ChalkFace face = data.getOrCreate(key);
        long now = level.getGameTime();
        int[] used = new int[palette.size()];
        boolean[] seen = new boolean[ChalkPixel.COUNT];

        for(int i = 0; i <  count; i++){
            int pixel = msg.pixels()[i];
            int slot = msg.palette()[i];
            if(pixel < 0 || pixel >= ChalkPixel.COUNT || seen[pixel]) continue;
            seen[pixel] = true;
            ChalkItem chalk = palette.entries().get(slot).chalk();
            if(face.set(pixel, chalk.getColor(), chalk.getVariant(), now)) used[slot]++;
        }

        if(face.isEmpty()){
            data.remove(key);
            return;
        }
        data.setDirty();

        int total = 0;
        for(int u : used) total += u;
        if(total == 0) return; //Nada mudou

        ChalkNetwork.syncFace(level, key, face);
        level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.PLAYERS, 0.5F, 1.4F);

        //Gasta durabilidade menos no criativo
        if(creative) return;
        for(int i = 0; i < used.length; i++){
            if(used[i] == 0) continue;
            int damage = (used[i]
                    + ChalkConfig.PIXELS_PER_DAMAGE - 1) / ChalkConfig.PIXELS_PER_DAMAGE;
            if(palette.damage(i, damage, player)){
                level.playSound(null, player.blockPosition(), SoundEvents.ITEM_BREAK,
                        SoundSource.PLAYERS, 0.8F, 0.8F + level.random.nextFloat() * 0.4F);
            }
        }
    }

    //Apaga o desenho da face, retorna true se tiver algo pra apagar
    public static boolean eraseFace(ServerLevel level, BlockPos pos, Direction dir){
        ChalkSavedData data = ChalkSavedData.of(level);
        FaceKey key = FaceKey.of(pos, dir);
        if(data.get(key) == null) return false;
        data.remove(key);
        ChalkNetwork.syncFace(level, key, null);
        return true;
    }
}
