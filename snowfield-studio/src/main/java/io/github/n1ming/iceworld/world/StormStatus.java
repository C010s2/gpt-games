package io.github.n1ming.iceworld.world;

import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.network.codec.StreamCodec;

import net.neoforged.neoforge.network.PacketDistributor;


public record StormStatus(boolean active) implements CustomPacketPayload {
        private static final Type<StormStatus> TYPE=new Type<>(IceWorld.id("tempest"));
        public Type<StormStatus> type(){return TYPE;}

    public static void register(net.neoforged.bus.api.IEventBus bus){
        bus.addListener((RegisterPayloadHandlersEvent event)->event.registrar("2").playToClient(StormStatus.TYPE,
            StreamCodec.of((b,p)->b.writeBoolean(p.active),b->new StormStatus(b.readBoolean())),(p,ctx)->io.github.n1ming.iceworld.client.Blizzard.receive(p.active)));




    }
    static void send(ServerLevel level,boolean storm){
        PacketDistributor.sendToPlayersInDimension(level,new StormStatus(storm));
    }
}
