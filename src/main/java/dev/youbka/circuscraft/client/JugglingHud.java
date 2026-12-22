package dev.youbka.circuscraft.client;

import dev.youbka.circuscraft.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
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
    private static int failureTicks, restartDelay, resultTicks;
    private static final float HIT_START = 70, HIT_END = 100;
    private static final float GLOVE_SCALE = 1.3F;
    private static final ResourceLocation EXPERIENCE_BACKGROUND =
            ResourceLocation.withDefaultNamespace("hud/experience_bar_background");
    private static float speed() { return Math.min(7.5F, 4F + score * 0.04F); }
    public static boolean hidesHeldBalls(InteractionHand renderedHand) {
        Minecraft mc = Minecraft.getInstance();
        return hand == renderedHand && mc.player != null && mc.player.isAlive()
                && mc.screen == null && mc.player.getItemInHand(renderedHand).is(ModItems.JUGGLING_BALLS);
    }
    public static boolean showing() {
        Minecraft mc=Minecraft.getInstance();
        return hand!=null && mc.player!=null && mc.screen==null && !mc.options.hideGui;
    }
    private static void sound(SoundEvent event,float pitch,float volume) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event,pitch,volume));
    }
    // Only the HUD is replaced; player experience and level remain untouched.
    private static void renderTimingBar(GuiGraphics g) {
        int x=g.guiWidth()/2-91, y=g.guiHeight()-29;
        g.blitSprite(EXPERIENCE_BACKGROUND,x,y,182,5);
        float progress=Mth.clamp((position-6F)/(HIT_END-6F),0F,1F);
        int width=Math.round(progress*180F);
        boolean error=attempted||failureTicks>0;
        boolean ready=!error && position>=HIT_START;
        int light=error?0xFFFF9999:ready?0xFFC9FF89:0xFFFFE598;
        int mid=error?0xFFDC4141:ready?0xFF80CB40:0xFFE2B844;
        int dark=error?0xFF9C2828:ready?0xFF448B24:0xFF9C7528;
        if(width>0){
            g.fill(x+1,y+1,x+1+width,y+2,light);
            g.fill(x+1,y+2,x+1+width,y+3,mid);
            g.fill(x+1,y+3,x+1+width,y+4,dark);
            for(int i=9;i<width;i+=10)
                g.fill(x+1+i,y+1,x+2+i,y+4,0x50000000);
        }
    }
    private static void renderScore(GuiGraphics g,Minecraft mc) {
        String value=Integer.toString(score);
        int x=(g.guiWidth()-mc.font.width(value))/2, y=g.guiHeight()-35;
        int color=failureTicks>0||attempted?0xFFFF7777:0xFFFFD66B;
        g.drawString(mc.font,value,x-1,y,0xFF000000,false);
        g.drawString(mc.font,value,x+1,y,0xFF000000,false);
        g.drawString(mc.font,value,x,y-1,0xFF000000,false);
        g.drawString(mc.font,value,x,y+1,0xFF000000,false);
        g.drawString(mc.font,value,x,y,color,false);
    }
    public static int visualSpeed() { return hand == null || failureTicks > 0 ? 0 : Math.round(speed()*100); }
    private static void fail() {
        failureTicks = 20;
        sound(SoundEvents.WOOL_FALL,.85F,.65F);
        // Render the result ourselves so the vanilla action bar cannot cover the gloves.
        resultTicks = 60;
    }
    public static void start(InteractionHand h) {
        if (hand != null || restartDelay > 0) return;
        hand = h; score = 0; flashTicks = 0; active = -1; resultTicks = 0;
        position = 6;
        nextBall();
        sound(SoundEvents.SNOWBALL_THROW,1.35F,.18F);
    }
    public static void tick(Minecraft mc) {
        if (restartDelay > 0) restartDelay--;
        if (mc.player == null || !mc.player.isAlive()) resultTicks = 0;
        else if (resultTicks > 0) resultTicks--;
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
        if (flashTicks > 0 && --flashTicks == 4) sound(SoundEvents.SNOWBALL_THROW,1.35F,.18F);
    }
    private static void nextBall() {
        attempted = false;
        lane = score % 4;
        target = score % 2;
    }
    public static boolean key(int key, int action) {
        if (hand != null && Minecraft.getInstance().screen == null && key == GLFW.GLFW_KEY_ESCAPE && action == GLFW.GLFW_PRESS) {
            hand = null; failureTicks = 0; restartDelay = 20; resultTicks = 0; return true;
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
            sound(SoundEvents.WOOL_HIT,1.45F,.55F);
            nextBall();
        }
        return true;
    }
    private static int statusOffset(Minecraft mc) {
        if (mc.player == null || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) return 0;
        // Reserve extra room for additional heart rows, including absorption.
        int rows = Mth.ceil((Math.max(mc.player.getMaxHealth(), mc.player.getHealth()) + mc.player.getAbsorptionAmount()) / 20F);
        return Math.max(0,rows-1)*10;
    }
    private static void renderResult(GuiGraphics g, Minecraft mc, int offset) {
        if(resultTicks<=0 || mc.player==null || mc.screen!=null || mc.options.hideGui) return;
        var message=net.minecraft.network.chat.Component.translatable("hud.circuscraft.juggling.result",score);
        float scale=Math.min(.8F,(g.guiWidth()-12F)/Math.max(1,mc.font.width(message)));
        g.pose().pushPose();
        g.pose().translate(g.guiWidth()/2F,g.guiHeight()-57F-offset,0);
        g.pose().scale(scale,scale,1F);
        g.drawCenteredString(mc.font,message,0,0,0xFFFFFFFF);
        g.pose().popPose();
    }
    public static void render(GuiGraphics g, float partial) {
        Minecraft mc = Minecraft.getInstance();
        int offset=statusOffset(mc);
        if (!showing()) {
            renderResult(g,mc,offset);
            return;
        }
        renderTimingBar(g);
        renderScore(g,mc);
        g.pose().pushPose();
        g.pose().translate(g.guiWidth()/2F,g.guiHeight()-70F-offset,0);
        g.pose().scale(.8F,.8F,1F);
        if(failureTicks==0 && attempted) {
            g.drawCenteredString(mc.font,net.minecraft.network.chat.Component.translatable("hud.circuscraft.juggling.early",score),0,-94,0xFF7777);
        }
        for(int i=0;i<2;i++){
            int x=i==0?-72:72;
            boolean error=(failureTicks>0||attempted)&&target==i;
            boolean ready=target==i && position>=HIT_START && !error;
            boolean catching=active==i && flashTicks>0;
            int frame=catching?Math.min(4,flashTicks):ready?1:0;
            int lift=ready?2:0;
            if(catching) lift-=Math.round(4F*(float)Math.sin(Math.PI*(5-flashTicks+partial)/5F));
            // Scale only the glove around the catch point, not the ball or labels.
            g.pose().pushPose();
            g.pose().translate(x,-21-lift,0);
            g.pose().scale(GLOVE_SCALE,GLOVE_SCALE,1F);
            JugglingGlove.render(g,i==0?-7:7,-16,i==1,frame,ready,error);
            g.pose().popPose();
            g.drawCenteredString(mc.font,net.minecraft.network.chat.Component.translatable(i==0?"hud.circuscraft.juggling.left":"hud.circuscraft.juggling.right"),x,5,0xFFFFFF);
        }
        if(position>=6){
            float t=net.minecraft.util.Mth.clamp((position-6+partial*speed())/88F,0,1);
            // The final quarter of the arc is the catch window.
            float end=target==0?-72:72;
            int x=Math.round(-end+2*end*t);
            int y=Math.round(-31-4*arcHeight*t*(1-t)*.75F);
            if(position>=94) y=-31+(int)Math.min(10,position-94);
            if(failureTicks>0) y=-21+(20-failureTicks)*3;
            drawBall(g,x,y,COLORS[lane]);
        }
        g.pose().popPose();
        renderResult(g,mc,offset);
    }
    private static void drawBall(GuiGraphics g,int x,int y,int color){
        for(int dy=-5;dy<=5;dy++){
            int half=(int)Math.sqrt(36-dy*dy);
            for(int dx=-half;dx<=half;dx++){
                float shade=0.68F+0.38F*Math.max(0F,1F-((dx+2)*(dx+2)+(dy+2)*(dy+2))/64F);
                if(dx*dx+dy*dy>=29) shade*=0.76F;
                int red=Math.min(255,(int)((color>>16&255)*shade));
                int green=Math.min(255,(int)((color>>8&255)*shade));
                int blue=Math.min(255,(int)((color&255)*shade));
                g.fill(x+dx,y+dy,x+dx+1,y+dy+1,0xFF000000|red<<16|green<<8|blue);
            }
        }
        g.fill(x-3,y-3,x,y-1,0xAFFFFFFF);
    }
}
