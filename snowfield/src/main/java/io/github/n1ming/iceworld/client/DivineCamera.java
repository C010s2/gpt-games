package io.github.n1ming.iceworld.client;

import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.boss.SnowGoddess;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import java.lang.reflect.Method;

import static io.github.n1ming.iceworld.client.Ceremony.ease;
import static java.lang.Math.*;

/** A render-only orbit. The player stays on the ground with full movement and input. */
@Mod.EventBusSubscriber(modid=IceWorld.ID,value=Dist.CLIENT)
public final class DivineCamera {
    private static boolean active,raised;
    private static double bearing;
    private static Method position;
    private static boolean unavailable;

    static void reset(){active=false;raised=false;}
    static void begin(Minecraft mc,SnowGoddess queen,int scene,int tick){
        reset();
        var p=mc.player;
        if(scene<1 || scene>3 || tick>15 || p==null || !p.isAlive() || p.isPassenger()
                || p.distanceToSqr(queen)>72*72 || mc.options.screenEffectScale().get()<.01
                || mc.options.keyShift.isDown() || !p.hasLineOfSight(queen) || unavailable)return;
        Vec3 d=p.position().subtract(queen.position());
        bearing=d.horizontalDistanceSqr()<.01?-toRadians(queen.yBodyRot):atan2(d.x,d.z);
        active=true;
    }
    @SubscribeEvent public static void hand(RenderHandEvent e){
        if(active && raised && DivineFinale.cinematic())e.setCanceled(true);
    }

    static void track(ViewportEvent.ComputeCameraAngles event,SnowGoddess queen,int scene,float tick){
        var mc=Minecraft.getInstance();
        var p=mc.player;
        if(!active)return;
        if(mc.level==null || p==null || !p.isAlive() || (p.hurtTime>0 && tick>12) || queen.level()!=mc.level
                || event.getCamera().getEntity()!=p || p.distanceToSqr(queen)>80*80 || mc.options.keyShift.isDown()
                || mc.options.screenEffectScale().get()<.01 || p.isPassenger()){
            reset();return;
        }
        Shot shot=frame(queen,scene,tick);
        double mix=shot.mix;
        raised=mix>.02;
        if(!raised)return;
        Vec3 origin=queen.getPosition((float)event.getPartialTick());
        double range=shot.range,look=shot.look,angle=shot.angle,eye=shot.eye;
        Vec3 focus=origin.add(0,look,0);
        Vec3 end=origin.add(sin(angle)*range,eye,cos(angle)*range);
        // Pull in before a column or a wall. Never expose the far side of a solid block.
        end=clear(mc,focus,end);
        var camera=event.getCamera();
        Vec3 start=camera.getPosition();
        end=clear(mc,start,start.lerp(end,mix));
        Vec3 v=focus.subtract(end);
        if(v.lengthSqr()<.25)return;
        try {
            // Forge 1.20.1 exposes yaw and pitch, but keeps Camera.setPosition(Vec3) protected.
            if(position==null)position=ObfuscationReflectionHelper.findMethod(Camera.class,"m_90581_",Vec3.class);
            position.invoke(camera,end);
        }catch(ReflectiveOperationException | RuntimeException failure){
            unavailable=true;reset();
            com.mojang.logging.LogUtils.getLogger().warn("Snowfield camera unavailable",failure);
            return;
        }
        float yaw=(float)toDegrees(atan2(-v.x,v.z));
        float pitch=(float)-toDegrees(atan2(v.y,v.horizontalDistance()));
        event.setYaw(event.getYaw()+(float)mix*Mth.wrapDegrees(yaw-event.getYaw()));
        event.setPitch(Mth.lerp((float)mix,event.getPitch(),pitch));
    }
    private record Shot(double range,double eye,double look,double angle,double mix) {}
    private static Shot frame(SnowGoddess queen,int scene,float tick){
        int length=switch(scene){case 1->180;case 2->220;default->440;};
        double t=Mth.clamp(tick/length,0,1);
        double mix=ease(0,scene==1?13:21,tick)*ease(length,length-20,tick);
        double up=Ceremony.lift(scene,t);
        double range,eye,look,angle;
        if(scene==1){
            double down=ease(.11,.83,t), close=ease(.48,.93,t);
            range=7.8-2.7*down-1.65*close+1.9*ease(.62,.72,t)*ease(.88,.73,t);
            eye=.91+.65*up+.8*close;
            look=up+1.32;
            angle=bearing+.42*sin(t*PI);
        }else if(scene==2){
            // Start close enough to read her wrists, arc alongside the spin,
            // pull back on the ice break, then find her eyes again.
            double flight=ease(.07,.45,t), hatch=ease(.56,.69,t)*ease(.91,.74,t);
            range=3.02+1.68*flight+2.24*hatch-1.4*ease(.78,.96,t);
            eye=.85+.92*up+.64*ease(.79,.94,t);
            look=up+1.17;
            angle=bearing+1.05*sin(PI*t)*cos(t*PI*.98);
        }else{
            double draw=ease(.31,.62,t),release=ease(.676,.835,t);
            // Stay inside the cinematic fog (19 blocks in the strongest gust).
            // Return with the petals and follow the same crystal as PhotonScore.
            double close=ease(.786,.942,t);
            range=3.76+2.18*ease(.06,.4,t)-2.6*draw+10.55*release-9.1*close;
            eye=1.25+.6*up+2.0*release-3.35*close;
            look=1.16+up+PhotonScore.afterglowHeight(t);
            angle=bearing-.85*sin(t*PI)+.32*release;
        }
        return new Shot(range,eye,look,angle,mix);
    }
    static double lens(SnowGoddess queen,int scene,float tick,double base){
        if(!active)return base;
        Shot shot=frame(queen,scene,tick);
        double desired=scene==3?72+12*ease(288,344,tick):70;
        double weight=shot.mix*Minecraft.getInstance().options.fovEffectScale().get();
        return Mth.lerp(weight,base,max(base,desired));
    }
    private static Vec3 clear(Minecraft mc,Vec3 start,Vec3 end){
        var hit=mc.level.clip(new ClipContext(start,end,ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,mc.player));
        if(hit.getType()==HitResult.Type.MISS)return end;
        Vec3 d=hit.getLocation().subtract(start);
        return start.add(d.normalize().scale(max(0,d.length()-.48)));
    }
    private DivineCamera(){}
}
