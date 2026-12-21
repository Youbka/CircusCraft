package dev.youbka.circuscraft.client;

import net.minecraft.client.gui.GuiGraphics;

/** Original 16x16 pixel sprites, drawn without texture filtering. */
final class JugglingGlove {
    private static final String[][] FRAMES = {
        {"................","......oo.oo.....","...oo.owoowo....","..owooowoowo....","..owwowwwowo....","..owwwwwwwwo....",".oowwwwwwwwo....","owowwwwwwwso....","owwwwwwwwwso....",".owwwwwwwsso....","..owwwwwssso....","...osssssso.....","....occcco......","....occcco......","....oooooo......","................"},
        {"................","................",".....oo.oo......","..oo.owoowo.....",".owooowoowo.....",".owwwwwwwwo.....",".owwwwwwwso.....","owowwwwwwsso....","owwwwwwwssso....",".owwwwwssso.....","..owwwsssso.....","...ossssso......","....occcco......","....occcco......","....oooooo......","................"},
        {"................","................","................","................","....oooooooo....","...owwowwowso...","..owwowwowwso...","..owwwwwwwwso...","..owwssssssso...","...owwwsssso....","...owwssssso....","....ossssso.....","....occcco......","....occcco......","....oooooo......","................"}
    };
    static void render(GuiGraphics g,int center,int top,boolean mirror,int frame,boolean ready,boolean error) {
        String[] pixels=FRAMES[frame];
        int outline=error?0xFF9F3038:ready?0xFFEACD79:0xFF4A4244;
        for(int y=0;y<16;y++) for(int x=0;x<16;x++){
            char p=pixels[y].charAt(x);
            if(p=='.') continue;
            int color=switch(p){
                case 'o' -> outline;
                case 'w' -> error?0xFFFFB8B8:0xFFFFF7E8;
                case 's' -> error?0xFFCB777C:0xFFC9C2BC;
                case 'c' -> error?0xFFA84B50:0xFFB79D79;
                default -> 0xFFFFFFFF;
            };
            int px=center-16+2*(mirror?15-x:x);
            g.fill(px,top+2*y,px+2,top+2*y+2,color);
        }
    }
    private JugglingGlove(){}
}
