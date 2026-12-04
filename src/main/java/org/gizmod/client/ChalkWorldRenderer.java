package org.gizmod.client;

import org.gizmod.ChalkConfig;
import org.gizmod.Gizmod;
import org.gizmod.chalk.ChalkClientCache;
import org.gizmod.chalk.ChalkPixel;
import org.gizmod.chalk.ChalkVariant;
import org.gizmod.chalk.FaceKey;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;

@Mod.EventBusSubscriber(modid = Gizmod.MODID, value = Dist.CLIENT, bus =
        Mod.EventBusSubscriber.Bus.FORGE)
public final class ChalkWorldRenderer {
    private static ResourceLocation whiteTexture;

    private ChalkWorldRenderer() {}

    //Textura branca de 1x1 pixel criada por código, os desenhos usam só a cor do vértice
    private static ResourceLocation whiteTexture() {
        if (whiteTexture == null) {
            NativeImage image = new NativeImage(1, 1, false);
            image.setPixelRGBA(0, 0, 0xFFFFFFFF);
            whiteTexture = Minecraft.getInstance().getTextureManager()
                    .register(Gizmod.MODID + "_white", new DynamicTexture(image));
        }
        return whiteTexture;
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        //Roda antes dos blocos translúcidos para a água ficar por cima do desenho
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;

        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null || ChalkClientCache.all().isEmpty()) return;

        boolean nightVision = mc.player.hasEffect(MobEffects.NIGHT_VISION);
        Vec3 cam = event.getCamera().getPosition();
        double maxDistSq = ChalkConfig.RENDER_DISTANCE * ChalkConfig.RENDER_DISTANCE;

        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        RenderType renderType = RenderType.entityCutoutNoCull(whiteTexture());
        VertexConsumer consumer = buffers.getBuffer(renderType);

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(-cam.x, -cam.y, -cam.z);
        PoseStack.Pose pose = poseStack.last();

        for (Map.Entry<FaceKey, byte[]> entry : ChalkClientCache.all().entrySet()) {
            BlockPos pos = entry.getKey().blockPos();
            Direction dir = entry.getKey().dir();

            double dx = pos.getX() + 0.5 - cam.x;
            double dy = pos.getY() + 0.5 - cam.y;
            double dz = pos.getZ() + 0.5 - cam.z;
            if (dx * dx + dy * dy + dz * dz > maxDistSq) continue;
            if (!level.hasChunkAt(pos)) continue;

            BlockPos front = pos.relative(dir); //Espaço à frente da face
            //Pula faces tampadas por outro bloco
            if (level.getBlockState(front).isSolidRender(level, front)) continue;
            int blockLight = LevelRenderer.getLightColor(level, front);

            byte[] pixels = entry.getValue();
            for (int i = 0; i < ChalkPixel.COUNT; i++) {
                byte b = pixels[i];
                if (!ChalkPixel.isPresent(b)) continue;

                ChalkVariant variant = ChalkPixel.variant(b);
                //Giz PHANTOM só aparece com NIGHT_VISION
                if (variant == ChalkVariant.PHANTOM && !nightVision) continue;
                int light = variant == ChalkVariant.GLOWING ? LightTexture.FULL_BRIGHT : blockLight;

                int rgb = ChalkPixel.rgb(ChalkPixel.color(b));
                FaceGeometry.quad(consumer, pose, pos, dir, i % ChalkPixel.SIZE,
                        i / ChalkPixel.SIZE,
                        (rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, light);
            }
        }

        poseStack.popPose();
        buffers.endBatch(renderType);
    }
}
