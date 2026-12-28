package io.github.n1ming.iceworld.world;

import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public record StormStatus(boolean active) {
    private static SimpleChannel channel;
    public static void register(){
        channel=NetworkRegistry.newSimpleChannel(IceWorld.id("tempest"),()->"1","1"::equals,"1"::equals);
        channel.messageBuilder(StormStatus.class,0,NetworkDirection.PLAY_TO_CLIENT)
                .encoder((p,b)->b.writeBoolean(p.active))
                .decoder(b->new StormStatus(b.readBoolean()))
                .consumerMainThread((p,ctx)->io.github.n1ming.iceworld.client.Blizzard.receive(p.active)).add();
    }
    static void send(ServerLevel level,boolean storm){
        channel.send(PacketDistributor.DIMENSION.with(level::dimension),new StormStatus(storm));
    }
}
