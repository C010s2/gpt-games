package io.github.n1ming.iceworld.bow;

import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.n1ming.iceworld.Gear;
import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import java.util.*;

@Mod.EventBusSubscriber(modid=IceWorld.ID, value=Dist.CLIENT)
public final class CrystalVfx {
    private static final int ICE=0x36e4ff, WHITE=0xdcffff, VIOLET=0x895dff, BLUE=0x2371f0, GOLD=0xffc16c;
    private static final double TAU=2*Math.PI;
    private static final Vec3 UP=new Vec3(0,1,0),X=new Vec3(1,0,0),Z=new Vec3(0,0,1);
    private static ClientLevel scene;
    private static final Map<Integer,Path> paths=new LinkedHashMap<>();
    private static final List<Wave> waves=new ArrayList<>();

    private static class Path {
        final CrystalBow.Flash flash;
        final Deque<Vec3> history=new ArrayDeque<>();
        int age;
        int gone;
        Path(CrystalBow.Flash flash){this.flash=flash;history.add(flash.at());}
        boolean tick(){
            age++;
            if(gone==0 && scene.getEntity(flash.id()) instanceof AbstractArrow arrow && arrow.getDeltaMovement().lengthSqr()>.02){
                if(arrow.position().distanceToSqr(history.getLast())>100) history.clear();
                history.add(arrow.position());
                while(history.size()>6)history.removeFirst();
            }else if(gone>0 || age>6)gone++;
            return gone>5 || age>150;
        }
    }
    private static class Wave {
        final CrystalBow.Flash flash;
        int age;
        Wave(CrystalBow.Flash f){flash=f;}
        int life(){return flash.full()?22:12;}
    }

    private static void validate() {
        ClientLevel current=Minecraft.getInstance().level;
        if(scene!=current){scene=current;paths.clear();waves.clear();}
    }

    static void receive(CrystalBow.Flash flash){
        validate();
        if(scene==null)return;
        if(flash.hit()){
            Path path=paths.get(flash.id());
            if(path!=null){
                path.gone=1;
                if(path.history.getLast().distanceToSqr(flash.at())<144)path.history.add(flash.at());
            }
            if(waves.size()>=36)waves.remove(0);
            waves.add(new Wave(flash));
        }else{
            if(paths.size()>=48)paths.remove(paths.keySet().iterator().next());
            paths.put(flash.id(),new Path(flash));
        }
    }

    @SubscribeEvent public static void update(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;
        validate();
        if(scene==null || Minecraft.getInstance().isPaused())return;
        paths.values().removeIf(Path::tick);
        waves.removeIf(w->++w.age>=w.life());
    }

    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        validate();
        if(scene==null)return;
        var mc=Minecraft.getInstance();
        Vec3 eye=e.getCamera().getPosition();
        float dt=e.getPartialTick();
        var src=mc.renderBuffers().bufferSource();
        var mesh=new Mesh(src.getBuffer(RenderType.lightning()),e.getPoseStack().last().pose(),eye);
        for(Player p:scene.players()){
            if(!p.isUsingItem() || !p.getUseItem().is(Gear.BOW.get()) || p.distanceToSqr(eye)>2500 || p.isInvisible())continue;
            Vec3 look=p.getViewVector(dt);
            Vec3 center=p.getEyePosition(dt).add(look.scale(1.54));
            if(mc.player==p && mc.options.getCameraType().isFirstPerson()){
                var q=e.getCamera().getLookVector();
                look=new Vec3(q.x(),q.y(),q.z());
                center=eye.add(look.scale(1.54));
            }
            mesh.charge(center,look,p.getTicksUsingItem()+dt);
        }
        for(Path path:paths.values())mesh.trail(path,dt);
        for(Wave wave:waves) if(eye.distanceToSqr(wave.flash.at())<96*96)mesh.burst(wave,dt);
        src.endBatch(RenderType.lightning());
    }

    // Emissive additive triangles and camera-facing ribbons. All coordinates below
    // are world-space doubles until subtraction of the camera at the last step.
    private record Mesh(VertexConsumer v, Matrix4f m, Vec3 eye) {
        void point(Vec3 p,int c,double opacity){
            v.vertex(m,(float)(p.x-eye.x),(float)(p.y-eye.y),(float)(p.z-eye.z))
                    .color(c>>16&255,c>>8&255,c&255,(int)(255*Mth.clamp(opacity,0,1))).endVertex();
        }
        void strip(Vec3 a,Vec3 b,double w,int color,double alpha){
            Vec3 right=eye.subtract(a).cross(b.subtract(a)).normalize().scale(w);
            point(a.add(right),color,alpha);point(a.subtract(right),color,alpha);
            point(b.subtract(right),color,alpha);point(b.add(right),color,alpha);
        }
        void ray(Vec3 a,Vec3 b,double w,int color,double alpha){
            strip(a,b,w*3.3,color,alpha*.15);
            strip(a,b,w,color,alpha);
        }
        static Vec3 side(Vec3 n){return n.cross(Math.abs(n.y)>.95?Z:UP).normalize();}
        static Vec3 radial(Vec3 u,Vec3 v,double angle){
            return u.scale(Math.cos(angle)).add(v.scale(Math.sin(angle)));
        }
        void gem(Vec3 base,Vec3 tip,double r,int color,double alpha){
            Vec3 axis=tip.subtract(base).normalize();
            Vec3 u=side(axis),v=axis.cross(u),mid=base.lerp(tip,.32);
            for(int i=0;i<5;i++){
                Vec3 a=mid.add(radial(u,v,i*TAU/5).scale(r));
                Vec3 b=mid.add(radial(u,v,(i+1)*TAU/5).scale(r));
                point(base,BLUE,.48*alpha);point(a,color,.25*alpha);
                point(tip,WHITE,.8*alpha);point(b,BLUE,alpha*.65);
                strip(a,tip,r*.048,WHITE,alpha*.75);
            }
        }
        void circle(Vec3 o,Vec3 u,Vec3 v,double r,double phase,int count,int color,double w,double alpha){
            Vec3 a=o.add(radial(u,v,phase).scale(r));
            for(int i=1;i<=count;i++){
                Vec3 b=o.add(radial(u,v,phase+i*TAU/count).scale(r));
                ray(a,b,w,color,alpha);a=b;
            }
        }
        void charge(Vec3 p,Vec3 look,float tick){
            double t=Math.min(1,tick/20),op=.68*Math.min(1,tick/5);
            Vec3 u=side(look),v=look.cross(u);
            double phi=tick*.027, r=.38+.14*t+.013*Math.sin(tick*.24);
            circle(p,u,v,r,phi,48,ICE,.0026,op);
            circle(p,u,v,r*1.08,-phi,48,VIOLET,.004,op*.87);
            circle(p,u,v,r*.78,-phi,6,ICE,.002,op);
            if(t==1)circle(p,u,v,r*.95,phi,6,GOLD,.002,op*.9);
            for(int i=0;i<6;i++){
                Vec3 dir=radial(u,v,i*TAU/6+phi),side=look.cross(dir);
                Vec3 root=p.add(dir.scale(.84*r)),tip=p.add(dir.scale(r*(1.13+.18*t)));
                gem(root,tip,.019+.013*t,i%2==0?VIOLET:ICE,op*1.13);
                for(int s:new int[]{-1,1}){
                    Vec3 edge=p.add(dir.scale(r*.77)).add(side.scale(s*.055));
                    ray(p.add(dir.scale(r*.9)),edge,.004,ICE,op);
                    ray(edge,edge.add(dir.scale(-r*.10)),.003,GOLD,op);
                }
                if(t>.35){
                    double k=(tick*.041+i*.37)%1;
                    Vec3 path=radial(u,v,-phi*2+i*TAU/6);
                    Vec3 a=p.add(path.scale(r*(1.8-.9*k))).add(look.scale((k-1)*.4));
                    gem(a,a.add(look.subtract(path).scale(.05)),.012,ICE,Math.sin(k*Math.PI)*op);
                }
            }
        }
        void trail(Path path,float dt){
            var points=new ArrayList<>(path.history);
            if(path.gone==0 && scene.getEntity(path.flash.id()) instanceof AbstractArrow arrow){
                if(points.size()>1)points.remove(points.size()-1);
                points.add(arrow.getPosition(dt));
            }
            if(points.size()<2 || points.get(points.size()-1).distanceToSqr(eye)>110*110)return;
            double fade=1-(path.gone+dt)/6.0, mul=path.flash.full()?1.4:1;
            Vec3 axis=path.flash.velocity().normalize(),u=side(axis),v=axis.cross(u);
            for(int j=1;j<points.size();j++){
                Vec3 a=points.get(j-1),b=points.get(j);
                double k=(double)j/(points.size()-1);
                if(a.distanceToSqr(eye)<.75)a=a.lerp(b,.45);
                ray(a,b,mul*k*.062,BLUE,fade*k*.5);ray(a,b,mul*k*.024,WHITE,fade*k);
                for(int s:new int[]{1,-1}){
                    double phase=(path.age+j-points.size()-dt*.4)*1.3;
                    Vec3 from=a.add(radial(u,v,phase).scale(s*.19*mul)),to=b.add(radial(u,v,phase+1.3).scale(s*.19*mul));
                    ray(from,to,.019*k,s>0?ICE:VIOLET,k*fade);
                }
            }
            Vec3 nose=points.get(points.size()-1);
            if(nose.distanceToSqr(eye)>1)gem(nose.subtract(axis.scale(.63)),nose.add(axis.scale(.48)),.135*mul,ICE,fade);
        }
        void burst(Wave wave,float dt){
            double k=(wave.age+dt)/wave.life(),rise=Math.min(1,k*4),op=1-k*k;
            double size=wave.flash.full()?3.5:1.25;
            Vec3 o=wave.flash.at().add(0,.07,0);
            double r=size*(1-Math.pow(1-k,4)),phase=k*1.1;
            circle(o,X,Z,r,0,36,ICE,.044,op);
            circle(o.add(0,.16,0),X,Z,r*.87,phase,6,VIOLET,.029,op);
            for(int i=0;i<12;i++){
                Vec3 dir=radial(X,Z,TAU*i/12);
                Vec3 a=o.add(dir.scale(size*(.27+.21*k))).add(0,-.15*size,0);
                Vec3 b=a.add(dir.scale(size*rise*(.18+.2*k))).add(0,(i%2==0?.64:.37)*size*rise*(1-.56*k),0);
                gem(a,b,.069*size*rise,i%2==0?ICE:VIOLET,op);
                ray(o.add(dir.scale(size*k*.3)),o.add(dir.scale(r)),.027,WHITE,.65*op);
            }
        }
    }
}
