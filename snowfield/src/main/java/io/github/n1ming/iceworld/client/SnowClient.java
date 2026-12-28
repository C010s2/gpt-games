package io.github.n1ming.iceworld.client;

import io.github.n1ming.iceworld.Gear;
import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.boss.Bosses;
import io.github.n1ming.iceworld.world.SnowWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = IceWorld.ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class SnowClient {
    @SubscribeEvent
    public static void bowProperties(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(Gear.BOW.get(), ResourceLocation.withDefaultNamespace("pulling"),
                    (stack, level, user, seed) -> user != null && user.isUsingItem() && user.getUseItem() == stack ? 1F : 0F);
            ItemProperties.register(Gear.BOW.get(), ResourceLocation.withDefaultNamespace("pull"),
                    (stack, level, user, seed) -> user != null && user.getUseItem() == stack
                            ? Math.min(1F, user.getTicksUsingItem() / 20F) : 0F);
        });
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(Bosses.TROLL.get(), c -> new SovereignRenderer<>(c, "troll", 4.5f));
        e.registerEntityRenderer(Bosses.EMPEROR.get(), c -> new SovereignRenderer<>(c, "emperor", .53f));
        e.registerEntityRenderer(Bosses.GODDESS.get(), c -> new SovereignRenderer<>(c, "goddess", .5f));
        e.registerEntityRenderer(Bosses.ORB.get(), c -> new ThrownItemRenderer<>(c, 1.8F, true));
    }

    @Mod.EventBusSubscriber(value = Dist.CLIENT, modid = IceWorld.ID)
    public static final class Score {
        private static Music playing;
        private static int retry, mode=-1, journey;
        private static Music choose(int scene) {
            var entry=switch(scene) {
                case 1 -> IceWorld.DUEL;
                case 2 -> IceWorld.SCEPTER;
                case 3 -> IceWorld.WYRM;
                case 4 -> IceWorld.KNELL;
                case 5 -> IceWorld.ROSE;
                case 6 -> IceWorld.SILK;
                case 7 -> IceWorld.HALL;
                case 8 -> IceWorld.CROWN;
                default -> (journey++ & 1)==0 ? IceWorld.ROAM : IceWorld.MUSIC;
            };
            return new Music(Holder.direct(entry.get()),10,30,true);
        }

        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            var music = mc.getMusicManager();
            if (mc.level == null || !mc.level.dimension().equals(SnowWorld.KEY)) {
                if (playing != null) music.stopPlaying(playing);
                playing = null;
                mode = -1;
                retry = 0;
                return;
            }
            if (DivineFinale.cinematic()) {
                if(playing!=null)music.stopPlaying(playing);
                playing=null;
                retry=0;
                return;
            }
            if (mc.isPaused() || --retry > 0) return;
            retry = 8;
            if (mc.options.getSoundSourceVolume(SoundSource.MASTER) == 0 ||
                    mc.options.getSoundSourceVolume(SoundSource.MUSIC) == 0) return;
            int scene=ThroneHud.score();
            if (playing==null || mode!=scene || !music.isPlayingMusic(playing)) {
                mode=scene;
                playing=choose(scene);
                music.stopPlaying();
                music.startPlaying(playing);
            }
        }
    }
}
