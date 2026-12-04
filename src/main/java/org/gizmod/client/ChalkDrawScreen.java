package org.gizmod.client;

import org.gizmod.chalk.ChalkClientCache;
import org.gizmod.chalk.ChalkPixel;
import org.gizmod.chalk.FaceKey;
import org.gizmod.item.ChalkPalette;
import org.gizmod.network.ChalkNetwork;
import org.gizmod.network.DrawPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.Map;

public class ChalkDrawScreen extends Screen {
    private static final int SIZE = ChalkPixel.SIZE; //Pixels por lado da grade
    private static final int SLOT = 20; //Tamanho de cada cor na paleta

    private final BlockPos pos;
    private final Direction face;
    private final InteractionHand hand;
    private final ChalkPalette palette;
    //Pixels que já estavam desenhados na face
    private final byte[] existing;
    //Pixels novos desta sessão com o índice da cor de cada um
    private final Map<Integer, Integer> pending = new LinkedHashMap<>();

    private int selected = 0;
    private int paintMode = 0; //Valor 0 parado, 1 pintando e 2 removendo
    private int lastCell = -1;
    private int cell; //Tamanho de cada célula em pixels de tela
    private int grid; //Tamanho total da grade
    private int gridLeft, gridTop, paletteLeft, paletteTop;

    public ChalkDrawScreen(BlockPos pos, Direction face, InteractionHand hand,
                           ChalkPalette palette) {
        super(Component.translatable("gui.gizmod.draw.title"));
        this.pos = pos;
        this.face = face;
        this.hand = hand;
        this.palette = palette;
        byte[] cached = ChalkClientCache.get(FaceKey.of(pos, face));
        this.existing = cached == null ? new byte[ChalkPixel.COUNT] : cached;
    }

    @Override
    protected void init() {
        cell = Mth.clamp((height - 110) / SIZE, 4, 10);
        grid = SIZE * cell;
        int top = (height - (grid + 68)) / 2;
        gridLeft = (width - grid) / 2;
        gridTop = top + 14;
        paletteTop = gridTop + grid + 8;
        paletteLeft = (width - palette.size() * SLOT) / 2;

        int buttonWidth = 70;
        int gap = 6;
        int bx = (width - (3 * buttonWidth + 2 * gap)) / 2;
        int by = paletteTop + SLOT + 6;
        addRenderableWidget(Button.builder(Component.translatable("gui.gizmod.draw.done"), b ->
                        finish())
                .bounds(bx, by, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.gizmod.draw.undo_all"), b ->
                        pending.clear())
                .bounds(bx + buttonWidth + gap, by, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.gizmod.draw.cancel"), b ->
                        onClose())
                .bounds(bx + 2 * (buttonWidth + gap), by, buttonWidth, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);

        Component count = Component.translatable("gui.gizmod.draw.pixels", pending.size());
        g.drawString(font, title, gridLeft, gridTop - 12, 0xFFFFFF);
        g.drawString(font, count, gridLeft + grid - font.width(count), gridTop - 12, 0xAAAAAA);

        //Desenha a grade com fundo quadriculado, pixels existentes e pixels novos
        for (int i = 0; i < ChalkPixel.COUNT; i++) {
            int x = gridLeft + (i % SIZE) * cell;
            int y = gridTop + (i / SIZE) * cell;
            int background = ((i % SIZE) + (i / SIZE)) % 2 == 0 ? 0xFF6F6F6F : 0xFF787878;
            g.fill(x, y, x + cell, y + cell, background);

            Integer pendingSlot = pending.get(i);
            if (pendingSlot != null) {
                int rgb = ChalkPixel.rgb(palette.entries().get(pendingSlot).chalk().getColor());
                g.fill(x, y, x + cell, y + cell, 0xFF000000 | rgb);
            } else if (ChalkPixel.isPresent(existing[i])) {
                g.fill(x, y, x + cell, y + cell,
                        0xFF000000 | ChalkPixel.rgb(ChalkPixel.color(existing[i])));
            }
        }
        g.renderOutline(gridLeft - 1, gridTop - 1, grid + 2, grid + 2, 0xFFFFFFFF);

        int hover = cellAt(mouseX, mouseY);
        if (hover >= 0) {
            g.renderOutline(gridLeft + (hover % SIZE) * cell, gridTop + (hover / SIZE) * cell, cell,
                    cell, 0xFFFFFFFF);
        }

        //Desenha a paleta com os próprios gizes como ícones
        for (int i = 0; i < palette.size(); i++) {
            int x = paletteLeft + i * SLOT;
            ItemStack stack = palette.entries().get(i).stack();
            if (i == selected) {
                g.fill(x, paletteTop, x + SLOT, paletteTop + SLOT, 0x66FFFFFF);
                g.renderOutline(x, paletteTop, SLOT, SLOT, 0xFFFFFFFF);
            }
            g.renderItem(stack, x + 2, paletteTop + 2);
            g.renderItemDecorations(font, stack, x + 2, paletteTop + 2);
        }

        super.render(g, mouseX, mouseY, partialTick); //Renderiza os botões

        int paletteHover = paletteIndexAt(mouseX, mouseY);
        if (paletteHover >= 0) {
            g.renderTooltip(font, palette.entries().get(paletteHover).stack(), mouseX, mouseY);
        }
    }

    //Mouse e teclado

    private int cellAt(double mx, double my) {
        int cx = (int) Math.floor((mx - gridLeft) / cell);
        int cy = (int) Math.floor((my - gridTop) / cell);
        if (cx < 0 || cy < 0 || cx >= SIZE || cy >= SIZE) return -1;
        return cy * SIZE + cx;
    }

    private int paletteIndexAt(double mx, double my) {
        if (my < paletteTop || my >= paletteTop + SLOT) return -1;
        int index = (int) Math.floor((mx - paletteLeft) / SLOT);
        return (index >= 0 && index < palette.size()) ? index : -1;
    }

    private void apply(int cellIndex, boolean erase) {
        if (cellIndex < 0) return;
        if (erase) {
            pending.remove(cellIndex);
        } else {
            pending.put(cellIndex, selected);
        }
    }

    //Pinta ou remove as células entre duas posições para o traço não ter falhas
    private void applyLine(int from, int to, boolean erase) {
        if (from < 0 || from == to) {
            apply(to, erase);
            return;
        }
        int x0 = from % SIZE, y0 = from / SIZE, x1 = to % SIZE, y1 = to / SIZE;
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int s = 0; s <= steps; s++) {
            int x = Math.round(x0 + (x1 - x0) * s / (float) steps);
            int y = Math.round(y0 + (y1 - y0) * s / (float) steps);
            apply(y * SIZE + x, erase);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;

        int paletteIndex = paletteIndexAt(mx, my);
        if (paletteIndex >= 0 && button == 0) {
            selected = paletteIndex;
            return true;
        }
        int cellIndex = cellAt(mx, my);
        if (cellIndex >= 0 && (button == 0 || button == 1)) {
            paintMode = button == 0 ? 1 : 2;
            lastCell = cellIndex;
            apply(cellIndex, paintMode == 2);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (paintMode != 0) {
            int cellIndex = cellAt(mx, my);
            if (cellIndex >= 0) {
                applyLine(lastCell, cellIndex, paintMode == 2);
                lastCell = cellIndex;
            } else {
                lastCell = -1;
            }
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        paintMode = 0;
        lastCell = -1;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode >= GLFW.GLFW_KEY_1 && keyCode <= GLFW.GLFW_KEY_9) {
            int index = keyCode - GLFW.GLFW_KEY_1;
            if (index < palette.size()) {
                selected = index;
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void finish() {
        int n = pending.size();
        if (n > 0) {
            int[] pixels = new int[n];
            int[] colors = new int[n];
            int k = 0;
            for (Map.Entry<Integer, Integer> e : pending.entrySet()) {
                pixels[k] = e.getKey();
                colors[k] = e.getValue();
                k++;
            }
            ChalkNetwork.CHANNEL.sendToServer(new DrawPacket(pos, face, hand, pixels, colors));
        }
        onClose();
    }
}
