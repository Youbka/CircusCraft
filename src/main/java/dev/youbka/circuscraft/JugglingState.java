package dev.youbka.circuscraft;
import dev.youbka.circuscraft.item.ModItems;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import java.util.WeakHashMap;
public final class JugglingState {
    public interface Access { int circuscraft$getSpeed(); void circuscraft$setSpeed(int speed); }
    public static int speed(Player p) { return ((Access)p).circuscraft$getSpeed(); }
    public static boolean active(Player p) { return speed(p)>0; }
    public record Update(int speed) implements CustomPacketPayload {
        public static final Type<Update> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("circuscraft","juggling"));
        public static final StreamCodec<FriendlyByteBuf,Update> CODEC = StreamCodec.of((buf,p)->buf.writeVarInt(p.speed()),buf->new Update(buf.readVarInt()));
        public Type<Update> type(){return TYPE;}
    }
    private static final WeakHashMap<Player,Long> deadlines = new WeakHashMap<>();
    private static boolean valid(Player p){return p.isAlive() && !p.isSpectator() && (p.getMainHandItem().is(ModItems.JUGGLING_BALLS)||p.getOffhandItem().is(ModItems.JUGGLING_BALLS));}
    public static void initialize(){
        PayloadTypeRegistry.playC2S().register(Update.TYPE,Update.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Update.TYPE,(packet,ctx)->{
            var p=ctx.player();
            int s=packet.speed();
            ((Access)p).circuscraft$setSpeed(valid(p)&&s>=400&&s<=750?s:0);
            deadlines.put(p,p.level().getGameTime()+40);
        });
        ServerTickEvents.END_WORLD_TICK.register(world->{
            for(var p:world.players()) if(active(p)&&(!valid(p)||world.getGameTime()>deadlines.getOrDefault(p,0L))) ((Access)p).circuscraft$setSpeed(0);
        });
    }
}
