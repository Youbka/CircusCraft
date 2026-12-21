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
    private static float position;
    private static int lane, target;
    private static boolean attempted;
    private static final float arcHeight = 56;
    private static int failureTicks, restartDelay;
    private static final float HIT_START = 70, HIT_END = 100;
    private static float speed() { return Math.min(7.5F, 4F + score * 0.04F); }
    public static int visualSpeed() { return hand == null || failureTicks > 0 ? 0 : Math.round(speed()*100); }
    private static void fail() {
        failureTicks = 20;
        var player = Minecraft.getInstance().player;
        if (player != null) player.displayClientMessage(net.minecraft.network.chat.Component.translatable("hud.circuscraft.juggling.result", score), true);
    }
    public static void start(InteractionHand h) {
        if (hand != null || restartDelay > 0) return;
        hand = h; score = 0; flashTicks = 0; active = -1;
        position = 6;
        nextBall();
    }
    public static void tick(Minecraft mc) {
        if (restartDelay > 0) restartDelay--;
        if (hand == null) return;
        if (mc.player == null || !mc.player.isAlive() || mc.screen != null
                || !mc.player.getItemInHand(hand).is(ModItems.JUGGLING_BALLS)) {
            hand = null; failureTicks = 0; return;
        }
        if (failureTicks > 0) {
            if (--failureTicks == 0) { hand = null; restartDelay = 20; }
            return;
        }
        float step = speed();
        position += step;
        if (position > HIT_END) { fail(); return; }
        if (flashTicks > 0) flashTicks--;
    }
    private static void nextBall() {
        attempted = false;
        lane = score % 4;
        target = score % 2;
    }
    public static boolean key(int key, int action) {
        if (hand != null && Minecraft.getInstance().screen == null && key == GLFW.GLFW_KEY_ESCAPE && action == GLFW.GLFW_PRESS) {
            hand = null; failureTicks = 0; restartDelay = 20; return true;
        }
        return false;
    }
    public static boolean mouse(int button, int action) {
        if (hand == null || Minecraft.getInstance().screen != null || (button != GLFW.GLFW_MOUSE_BUTTON_LEFT && button != GLFW.GLFW_MOUSE_BUTTON_RIGHT)) return false;
        if (failureTicks == 0 && action == GLFW.GLFW_PRESS && button == target && !attempted) {
            attempted = true;
            if (position < HIT_START || position > HIT_END) return true;
            position = 6;
            score++; active = target; flashTicks = 5;
            nextBall();
        }
        return true;
    }
    public static void render(GuiGraphics g, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (hand == null || mc.screen != null || mc.options.hideGui) return;
        g.pose().pushPose();
        g.pose().translate(g.guiWidth()/2F,g.guiHeight()-40F,0);
        g.pose().scale(.8F,.8F,1F);
        g.fill(-96,-98,96,0,0xA0181818);
        g.drawCenteredString(mc.font,net.minecraft.network.chat.Component.translatable(failureTicks>0?"hud.circuscraft.juggling.missed":attempted?"hud.circuscraft.juggling.early":"hud.circuscraft.juggling.score",score),0,-94,failureTicks>0||attempted?0xFF7777:0xFFFFFF);
        for(int i=0;i<2;i++){
            int x=i==0?-72:72;
            boolean ready=target==i && position>=HIT_START && failureTicks==0 && !attempted;
            g.fill(x-16,-27,x+16,-4,(failureTicks>0||attempted)&&target==i?0xFFDE4141:active==i&&flashTicks>0?0xFF72C98B:ready?0xFFB4A653:0xFF565656);
            g.fill(x-13,-25,x+13,-7,0xFF242424);
            g.drawCenteredString(mc.font,net.minecraft.network.chat.Component.translatable(i==0?"hud.circuscraft.juggling.left":"hud.circuscraft.juggling.right"),x,-20,0xFFFFFF);
        }
        if(position>=6){
            float t=net.minecraft.util.Mth.clamp((position-6+partial*speed())/88F,0,1);
            // The final quarter of the arc is the catch window.
            float end=target==0?-72:72;
            int x=Math.round(-end+2*end*t);
            int y=Math.round(-31-4*arcHeight*t*(1-t)*.75F);
            if(position>=94) y=-31+(int)Math.min(10,position-94);
            if(failureTicks>0) y=-21+(20-failureTicks)*3;
            for(int dy=-5;dy<=5;dy++){
                int half=(int)Math.sqrt(36-dy*dy);
                g.fill(x-half,y+dy,x+half+1,y+dy+1,COLORS[lane]);
            }
            g.fill(x-3,y-3,x,y-1,0xAFFFFFFF);
        }
        g.pose().popPose();
    }
}
