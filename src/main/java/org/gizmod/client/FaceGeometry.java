package org.gizmod.client;

import org.gizmod.chalk.ChalkPixel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class FaceGeometry {
    private FaceGeometry() {}

    private static final float STEP = 1.0F / ChalkPixel.SIZE;

    //Distância em blocos entre o desenho e a face, aumente se tremer à distância
    public static final float OFFSET = 0.002F;

    //Por direção (índice get3DDataValue): origem, vetor da coluna u e vetor da linha v
    private static final float[][] BASIS = new float[6][];

    static {
        BASIS[Direction.DOWN.get3DDataValue()]  = new float[]{1, 0, 0,  -1, 0, 0,   0, 0, 1};
        BASIS[Direction.UP.get3DDataValue()]    = new float[]{0, 1, 0,   1, 0, 0,   0, 0, 1};
        BASIS[Direction.NORTH.get3DDataValue()] = new float[]{1, 1, 0,  -1, 0, 0,   0, -1, 0};
        BASIS[Direction.SOUTH.get3DDataValue()] = new float[]{0, 1, 1,   1, 0, 0,   0, -1, 0};
        BASIS[Direction.WEST.get3DDataValue()]  = new float[]{0, 1, 0,   0, 0, 1,   0, -1, 0};
        BASIS[Direction.EAST.get3DDataValue()]  = new float[]{1, 1, 1,   0, 0, -1,  0, -1, 0};
    }

    //Emite um quadrado, que é um pixel do desenho, na coluna e linha indicadas da face
    public static void quad(VertexConsumer vc, PoseStack.Pose pose, BlockPos pos, Direction dir,
                            int col, int row, int r, int g, int b, int light) {
        float[] k = BASIS[dir.get3DDataValue()];
        float nx = dir.getStepX();
        float ny = dir.getStepY();
        float nz = dir.getStepZ();

        for (int corner = 0; corner < 4; corner++) {
            int a = (corner == 2 || corner == 3) ? 1 : 0; //Ordem dos cantos: 0,0 0,1 1,1 1,0
            int c = (corner == 1 || corner == 2) ? 1 : 0;
            float fu = (col + a) * STEP;
            float fv = (row + c) * STEP;
            float x = pos.getX() + k[0] + k[3] * fu + k[6] * fv + nx * OFFSET;
            float y = pos.getY() + k[1] + k[4] * fu + k[7] * fv + ny * OFFSET;
            float z = pos.getZ() + k[2] + k[5] * fu + k[8] * fv + nz * OFFSET;
            vc.vertex(pose.pose(), x, y, z)
                    .color(r, g, b, 255)
                    .uv(0.5F, 0.5F)
                    .overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(light)
                    .normal(pose.normal(), nx, ny, nz)
                    .endVertex();
        }
    }
}
