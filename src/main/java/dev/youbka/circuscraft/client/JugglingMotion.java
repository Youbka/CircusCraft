package dev.youbka.circuscraft.client;

import dev.youbka.circuscraft.JugglingState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import java.util.WeakHashMap;

/** One continuous clock per observed player, shared by arms and ball renderer. */
public final class JugglingMotion {
    private static final WeakHashMap<AbstractClientPlayer, Motion> MOTIONS = new WeakHashMap<>();
    private static final class Motion {
        float previous, phase, speed, previousBlend, blend;
    }

    public static void tick(Minecraft mc) {
        if (mc.level == null) { MOTIONS.clear(); return; }
        for (AbstractClientPlayer p : mc.level.players()) {
            int speed = p == mc.player ? JugglingHud.visualSpeed() : JugglingState.speed(p);
            Motion m = MOTIONS.get(p);
            if (m == null) {
                if (speed <= 0) continue;
                m = new Motion();
                m.speed = speed;
                MOTIONS.put(p,m);
            }
            m.previous = m.phase;
            m.previousBlend = m.blend;
            if (speed > 0) {
                m.speed += (speed-m.speed)*.25F;
                m.blend = Math.min(1F,m.blend+.20F);
            } else {
                m.blend = Math.max(0F,m.blend-.20F);
            }
            m.phase += .055F*m.speed/400F;
            // Shift both endpoints together to preserve interpolation across the wrap.
            if (m.phase >= 2F) { m.phase -= 2F; m.previous -= 2F; }
            if (speed <= 0 && m.previousBlend == 0F && m.blend == 0F) MOTIONS.remove(p);
        }
    }

    public static float phase(AbstractClientPlayer p,float age) {
        Motion m=MOTIONS.get(p);
        return m==null?0F:Mth.lerp(Mth.clamp(age-p.tickCount,0F,1F),m.previous,m.phase);
    }

    public static float blend(AbstractClientPlayer p,float age) {
        Motion m=MOTIONS.get(p);
        if(m==null) return 0F;
        float t=Mth.lerp(Mth.clamp(age-p.tickCount,0F,1F),m.previousBlend,m.blend);
        return t*t*(3F-2F*t);
    }

    // Four-ball asynchronous fountain: two balls per hand, with staggered throws.
    public static final float DWELL = .18F;

    public static float ballPhase(float phase, int side, int index) {
        float t=phase+(side>0?.25F:0F)+index*.5F;
        return t-(float)Math.floor(t);
    }

    public static float handPhase(float phase,int side) {
        float t=2F*ballPhase(phase,side,0);
        return t-(float)Math.floor(t);
    }

    private JugglingMotion(){}
}
