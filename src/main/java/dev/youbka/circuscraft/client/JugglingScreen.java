package dev.youbka.circuscraft.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** First-stage interface prototype. No inventory mutations or failure rules yet. */
public final class JugglingScreen extends Screen {
    private static final int[] COLORS = {0xFFDE4141, 0xFF438CE5, 0xFF52BC45, 0xFFE9BC32};
    private int active = -1;
    private int flashTicks;

    public JugglingScreen() {
        super(Component.literal("Juggling"));
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Keep the world and the juggling HUD sharp; no vanilla menu blur or dimming.
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void tick() {
        if (flashTicks > 0) flashTicks--;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key >= GLFW.GLFW_KEY_1 && key <= GLFW.GLFW_KEY_4) {
            active = key - GLFW.GLFW_KEY_1;
            flashTicks = 5;
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int left = width / 2 - 88;
        int top = Math.max(12, height - 132);
        g.fill(left - 8, top - 18, left + 184, top + 100, 0xC0181818);
        g.drawCenteredString(font, title, width / 2, top - 12, 0xFFFFFF);
        for (int i = 0; i < 4; i++) {
            int x = left + i * 44;
            g.fill(x, top, x + 40, top + 68, 0x80373737);
            g.fill(x, top + 70, x + 40, top + 94, COLORS[i]);
            g.fill(x + 2, top + 72, x + 38, top + 92,
                    active == i && flashTicks > 0 ? 0x90FFFFFF : 0xA0202020);
            g.drawCenteredString(font, Integer.toString(i + 1), x + 20, top + 78, 0xFFFFFF);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}
