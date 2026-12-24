package dev.youbka.circuscraft.client;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.youbka.circuscraft.JugglingState;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
public final class JugglingLayer extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> {
    private static final int[] COLORS={0xDE4141,0x438CE5,0x52BC45,0xE9BC32};
    public JugglingLayer(RenderLayerParent<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> parent){super(parent);}
    public static float phase(AbstractClientPlayer p,float age){return JugglingMotion.phase(p,age);}
    @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer p,float swing,float amount,float partial,float age,float yaw,float pitch){
        float blend=JugglingMotion.blend(p,age);
        if(blend<=0F||p.isInvisible())return;
        float phase=phase(p,age);
        VertexConsumer v=buffers.getBuffer(RenderType.debugQuads());
        for(int i=0;i<4;i++){
            // Each ball traverses both hands on a closed, continuous curve.
            // Alternating depth separates the upward and return arcs.
            float t=(phase+i*.5F)*net.minecraft.util.Mth.PI;
            float c=net.minecraft.util.Mth.cos(t);
            float sin=net.minecraft.util.Mth.sin(t);
            float x=-.31F*c;
            float y=.30F-.80F*sin*sin;
            float z=-.57F+.085F*sin;
            // Fade in/out by scaling the balls at the hands rather than teleporting.
            y=.30F+(y-.30F)*blend;
            pose.pushPose();pose.translate(x,y,z);pose.scale(blend,blend,blend);
            ball(pose,v,COLORS[i]);pose.popPose();
        }
    }
    private static void ball(PoseStack pose,VertexConsumer v,int color){
        // Three stacked square sections form a small faceted, volumetric ball.
        float[] ys={-.075F,-.045F,.045F,.075F}, rs={.035F,.075F,.075F,.035F};
        for(int j=0;j<3;j++)for(int k=0;k<4;k++){
            float[] a=corner(rs[j],k),b=corner(rs[j],k+1),c=corner(rs[j+1],k+1),d=corner(rs[j+1],k);
            quad(pose,v,color,k%2==0?.85F:1F,a[0],ys[j],a[1],b[0],ys[j],b[1],c[0],ys[j+1],c[1],d[0],ys[j+1],d[1]);
        }
        for(int j:new int[]{0,3}){
            float r=rs[j],y=ys[j];
            quad(pose,v,color,j==0?1.15F:.65F,-r,y,-r,r,y,-r,r,y,r,-r,y,r);
        }
    }
    private static float[] corner(float r,int k){return switch(k%4){case 0->new float[]{-r,-r};case 1->new float[]{r,-r};case 2->new float[]{r,r};default->new float[]{-r,r};};}
    private static void quad(PoseStack p,VertexConsumer v,int c,float shade,float... xyz){
        int r=Math.min(255,(int)((c>>16&255)*shade)),g=Math.min(255,(int)((c>>8&255)*shade)),b=Math.min(255,(int)((c&255)*shade));
        for(int i=0;i<12;i+=3)v.addVertex(p.last().pose(),xyz[i],xyz[i+1],xyz[i+2]).setColor(r,g,b,255);
    }
}
