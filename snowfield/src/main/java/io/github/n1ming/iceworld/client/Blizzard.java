package io.github.n1ming.iceworld.client;

import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.world.SnowWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static java.lang.Math.min;

/** A weather front local to this dimension. The server only transmits the reign state. */
@Mod.EventBusSubscriber(modid=IceWorld.ID,value=Dist.CLIENT)
public final class Blizzard {
    private static ClientLevel world;
    private static boolean active;
    private static float strength, exposure=1;
    private static int elapsed;
    private static Gale sound;
    private static int retry;
    private static final RandomSource wind=RandomSource.create();
    private static void reset(ClientLevel next){
        if(world==next)return;
        if(sound!=null)Minecraft.getInstance().getSoundManager().stop(sound);
        sound=null;retry=0;strength=0;exposure=1;active=false;world=next;
    }
    public static void receive(boolean value){
        var level=Minecraft.getInstance().level;
        if(level!=null && level.dimension().equals(SnowWorld.KEY)){
            reset(level);
            active=value;
        }
    }
    private static float gust(){
        return .62f+.20f*Mth.sin(.042f*elapsed)+.18f*Mth.sin(.105f*elapsed);
    }
    private static class Gale extends AbstractTickableSoundInstance {
        Gale(){
            super(IceWorld.GALE.get(),SoundSource.WEATHER,RandomSource.create());
            relative=true;looping=true;attenuation=Attenuation.NONE;volume=.015f;
        }
        @Override public void tick(){
            if(strength<=0 || this!=Blizzard.sound){stop();return;}
            volume=strength*(.26f+.74f*exposure)*(.75f+.25f*gust())*(DivineFinale.cinematic()?.65f:1f);
            pitch=.926f+.113f*gust();
        }
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();
        reset(mc.level!=null && mc.level.dimension().equals(SnowWorld.KEY)?mc.level:null);
        if(world==null || mc.player==null || mc.isPaused())return;
        strength=Mth.approach(strength,active?1:0,active?.021f:.03125f);
        world.setThunderLevel(strength);
        if(strength==0){
            if(sound!=null){mc.getSoundManager().stop(sound);sound=null;}
            retry=0;
            return;
        }
        elapsed++;
        BlockPos pos=BlockPos.containing(mc.gameRenderer.getMainCamera().getPosition());
        blowSnow(mc);
        // Exposure is only for the wind mix and atmospheric fog. Snow outside
        // an open door must still be visible from a sheltered viewpoint.
        float outdoors=world.canSeeSky(pos)?1f:0f;
        exposure=Mth.approach(exposure,outdoors,.12f);
        if(--retry<=0){
            retry=30;
            var manager=mc.getSoundManager();
            if((sound==null || !manager.isActive(sound)) && mc.options.getSoundSourceVolume(SoundSource.WEATHER)>0
                    && mc.options.getSoundSourceVolume(SoundSource.MASTER)>0){
                sound=new Gale();manager.play(sound);
            }
        }
    }
    static boolean whiteout(net.minecraft.client.Camera camera){
        return strength>0 && world!=null && world==Minecraft.getInstance().level &&
                camera.getFluidInCamera()==FogType.NONE;
    }
    private static boolean clearAir(ViewportEvent event){
        return whiteout(event.getCamera());
    }
    @SubscribeEvent public static void fog(ViewportEvent.RenderFog event){
        if(!clearAir(event))return;
        float front=strength*(.09f+.91f*exposure);
        float limit=DivineFinale.cinematic()?24-5*gust():8.6f-4.05f*gust();
        float far=event.getFarPlaneDistance();
        // Reciprocal blend moves the fog in naturally over the first two seconds.
        if(far<=limit)return;
        event.setFarPlaneDistance(1/((1-front)/far+front/limit));
        event.setNearPlaneDistance(min(event.getNearPlaneDistance(),.48f/front));
        event.setCanceled(true);
    }
    @SubscribeEvent public static void shade(ViewportEvent.ComputeFogColor e){
        if(!clearAir(e))return;
        float f=strength*.98f;
        float snow=exposure*(.26f+.29f*gust());
        e.setRed(Mth.lerp(f,e.getRed(),.055f+snow));
        e.setGreen(Mth.lerp(f,e.getGreen(),.106f+snow));
        e.setBlue(Mth.lerp(f,e.getBlue(),.184f+snow));
    }
    // Leave precipitation to Minecraft. Add a crosswind of the game's own
    // snowflakes on the windward side. The vanilla particle engine handles
    // sprites, gravity, drag, collisions, lighting and world-space rendering.
    private static void blowSnow(Minecraft mc) {
        var camera=mc.gameRenderer.getMainCamera();
        if(!whiteout(camera))return;
        var eye=camera.getPosition();
        float blast=gust();
        double east=.39+.47*blast;
        double south=.13+.19*Mth.sin(.059f*elapsed);
        int budget=switch(mc.options.particles().get()){
            case ALL -> 322;
            case DECREASED -> 158;
            case MINIMAL -> 32;
        };
        int count=(int)(budget*strength*(.47f+.53f*blast)*(DivineFinale.cinematic()?.30f:1f));
        var pos=new BlockPos.MutableBlockPos();
        for(int i=0;i<count;i++){
            double lead=2.2+wind.nextDouble()*5.6;
            double x=eye.x-east*lead+(wind.nextDouble()-.5)*5.8;
            double y=eye.y-1.38+wind.nextDouble()*4.85;
            double z=eye.z-south*lead+(wind.nextDouble()-.5)*10.5;
            pos.set(x,y,z);
            if(!world.hasChunkAt(pos) || !world.canSeeSky(pos) || !world.isEmptyBlock(pos))continue;
            double speed=.78+wind.nextDouble()*.58;
            var snow=mc.particleEngine.createParticle(ParticleTypes.SNOWFLAKE,x,y,z,
                    east*speed,-.035-wind.nextDouble()*.18,south*speed+wind.nextDouble()*.12-.06);
            if(snow!=null){
                snow.setLifetime(14+wind.nextInt(9));
                snow.scale(.35f+wind.nextFloat()*.44f);
            }
        }
    }
}
