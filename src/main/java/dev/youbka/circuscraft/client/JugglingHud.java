package dev.youbka.circuscraft.client;

import dev.youbka.circuscraft.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.InteractionHand;
import org.lwjgl.glfw.GLFW;

public final class JugglingHud {
    private static final int[] COLORS = {0xFFDE4141, 0xFF438CE5, 0xFF52BC45, 0xFFE9BC32};
    private static InteractionHand hand;
    private static int flashTicks, active = -1, score;
    private static final float[] positions = new float[4];
    private static final float HIT_START = 70, HIT_END = 94;
    private static float speed() { return Math.min(7.5F, 4F + score * 0.08F); }
    private static void fail() {
        hand = null;
        var player = Minecraft.getInstance().player;
        if (player != null) player.displayClientMessage(net.minecraft.network.chat.Component.literal("Juggling: " + score), true);
    }
    public static void start(InteractionHand h) {
        if (hand != null) return;
        hand = h; score = 0; flashTicks = 0; active = -1;
        for (int i = 0; i < 4; i++) positions[i] = 6 - i * 100;
    }
    public static void tick(Minecraft mc) {
        if (hand == null) return;
        if (mc.player == null || !mc.player.isAlive() || mc.screen != null
                || !mc.player.getItemInHand(hand).is(ModItems.JUGGLING_BALLS)) {
            hand = null; return;
        }
        float step = speed();
        for (int i = 0; i < 4; i++) {
            positions[i] += step;
            if (positions[i] > HIT_END) { fail(); return; }
        }
        if (flashTicks > 0) flashTicks--;
    }
    public static boolean key(int key, int action) {
        if (hand == null || Minecraft.getInstance().screen != null) return false;
        if (key == GLFW.GLFW_KEY_ESCAPE && action == GLFW.GLFW_PRESS) {
            hand = null; return true;
        }
        if (key >= GLFW.GLFW_KEY_1 && key <= GLFW.GLFW_KEY_4) {
            if (action == GLFW.GLFW_PRESS) {
                int lane = key - GLFW.GLFW_KEY_1;
                if (positions[lane] < HIT_START || positions[lane] > HIT_END) { fail(); return true; }
                float last = Float.POSITIVE_INFINITY;
                for (int i = 0; i < 4; i++) if (i != lane) last = Math.min(last, positions[i]);
                positions[lane] = Math.min(-94, last - 100);
                score++; active = lane; flashTicks = 5;
            }
            return true;
        }
        return false;
    }
    public static void render(GuiGraphics g, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (hand == null || mc.screen != null || mc.options.hideGui) return;
        int width = g.guiWidth(), height = g.guiHeight();
        g.pose().pushPose();
        g.pose().translate(width / 2F, height - 40F, 0);
        g.pose().scale(0.8F, 0.8F, 1F);
        int left = -88, top = -100;
        g.fill(left - 8, top - 18, left + 184, top + 100, 0xC0181818);
        g.drawCenteredString(mc.font, "Juggling: " + score, 0, top - 12, 0xFFFFFF);
        for (int i = 0; i < 4; i++) {
            int x = left + i * 44;
            g.fill(x, top, x + 40, top + 68, 0x80373737);
            g.fill(x, top + 70, x + 40, top + 94, COLORS[i]);
            g.fill(x + 2, top + 72, x + 38, top + 92,
                    active == i && flashTicks > 0 ? 0x90FFFFFF : 0xA0202020);
            g.drawCenteredString(mc.font, Integer.toString(i + 1), x + 20, top + 78, 0xFFFFFF);
            float pos = positions[i];
            if (pos >= 6) {
                int y = top + (int)pos;
                int cx = x + 20;
                for (int dy = -5; dy <= 5; dy++) {
                    int half = (int)Math.sqrt(36 - dy * dy);
                    g.fill(cx-half, y+dy, cx+half+1, y+dy+1, COLORS[i]);
                }
                g.fill(cx-3,y-3,cx,y-1,0xAFFFFFFF);
            }
        }
        g.pose().popPose();
    }
}
