package io.github.n1ming.iceworld.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.boss.*;
import io.github.n1ming.iceworld.boss.BattleTrace.Arc;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4f;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static java.lang.Math.*;

/** Geometry for the troll's earthbreak and the emperor's crystal weapons. */
@Mod.EventBusSubscriber(modid=IceWorld.ID,value=Dist.CLIENT)
public final class BattleForms {
    private static final RenderType LIGHT=RenderType.entityTranslucentEmissive(IceWorld.id("textures/entity/regalia.png"),false);
    private static final Vec3 UP=new Vec3(0,1,0);
    private static final int ICE=0x44e7ff,WHITE=0xf3ffff,GOLD=0xffbc4c,BLUE=0x316bd7;
    private static final double TAU=2*PI;
    private static Vec3 radial(double a,double r){return new Vec3(cos(a)*r,0,sin(a)*r);}
    private static double clamp(double f){return max(0,min(f,1));}
    private static double ease(double a,double b,double t){double u=clamp((t-a)/(b-a));return u*u*(3-2*u);}
    // Solid shapes only. No overlays of the server's collision volumes.
    private record Mesh(VertexConsumer out, Matrix4f matrix, Vec3 eye){
        private void vertex(Vec3 p,int tint,double alpha){
            out.vertex(matrix,(float)(p.x-eye.x),(float)(p.y-eye.y),(float)(p.z-eye.z))
                .color(tint>>16&255,tint>>8&255,tint&255,(int)(255*clamp(alpha)))
                .uv(24.5f/128,24.5f/64).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(0,1,0).endVertex();
        }
        void quad(Vec3 a,Vec3 b,Vec3 c,Vec3 d,int tint,double opacity,double end){
            vertex(a,tint,opacity);vertex(b,tint,opacity);vertex(c,tint,end);vertex(d,tint,end);
        }
    }
    private final Mesh m;
    private BattleForms(Mesh mesh){m=mesh;}

    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        Minecraft mc=Minecraft.getInstance();
        if(mc.level==null)return;
        Vec3 eye=event.getCamera().getPosition();
        var buffer=mc.renderBuffers().bufferSource();
        float partial=mc.isPaused()?0:event.getPartialTick();
        BattleForms form=null;
        for(var mob:mc.level.entitiesForRendering()){
            BattleTrace trace;
            if(mob instanceof FrostTroll troll)trace=troll.arts();
            else if(mob instanceof IceEmperor emperor)trace=emperor.arts();
            else if(mob instanceof FrostOrb orb && orb.getItem().is(Items.BLUE_ICE))trace=null;
            else continue;
            if(!mob.isAlive() || mob.isInvisible() || mob.distanceToSqr(eye)>120*120 ||
                    (trace!=null && trace.view().isEmpty()))continue;
            if(form==null)form=new BattleForms(new Mesh(buffer.getBuffer(LIGHT),event.getPoseStack().last().pose(),eye));
            if(trace==null) {
                Vec3 at=mob.getPosition(partial);
                form.rock(at,1.32,mob.tickCount*.23+partial*.23,1);
            }else for(Arc arc:trace.view()){
                double age=arc.age(mc.level.getGameTime(),partial);
                if(age>=0 && age<=arc.kind().duration)form.draw(arc,age);
            }
        }
        if(form!=null)buffer.endBatch(LIGHT);
    }

    private void draw(Arc arc,double t){
        Vec3 o=arc.from();
        switch(arc.kind()){
            case QUAKE -> quake(arc,t);
            case SWEEP -> sweep(o,arc.vector(),t);
            case BOULDER -> {
                double f=ease(0,16,t);
                Vec3 stone=o.add(arc.vector().scale(4*(1-f))).add(0,1.3+16.1*f,0);
                rock(stone,.42+1.12*f,t*.22,ease(23,20,t));
                for(int j=0;j<6;j++){
                    double a=TAU*j/6+t*.28;
                    rock(stone.add(radial(a,2.8-f)).add(0,cos(a)*1.1,0),.28,a,ease(22,12,t));
                }
            }
            case IMPACT -> {
                double rise=ease(0,6,t)*ease(16,8,t);
                for(int j=0;j<11;j++){
                    Vec3 u=radial(j*TAU/11,1);
                    spire(o.add(u.scale(1.4)),u.scale(1.7).add(0,2+j%3,0),.66,rise,j);
                }
            }
            case GATE -> gate(o,arc.vector(),t);
            case BLADE -> blade(arc,t);
            case TRAP -> trap(o.add(0,.1,0),t);
        }
    }

    /** Jagged basalt with pale exposed ice facets. */
    private void rock(Vec3 o,double radius,double angle,double alpha){
        Vec3 top=o.add(radius*.17,radius*.97,-radius*.13),base=o.add(0,-radius*.92,0);
        for(int i=0;i<7;i++){
            double a=angle+TAU*i/7,b=a+TAU/7;
            Vec3 u=o.add(radial(a,radius)).add(0,cos(a*3)*.17*radius,0);
            Vec3 v=o.add(radial(b,radius)).add(0,cos(b*3)*.17*radius,0);
            m.quad(u,v,top,top,i%3==0?0x92dfff:0x315784,alpha,alpha);
            m.quad(v,u,base,base,i%2==0?0x152040:0x223357,alpha,alpha);
        }
    }
    private void spire(Vec3 base,Vec3 extent,double radius,double amount,int seed){
        if(amount<.01)return;
        Vec3 tip=base.add(extent.scale(amount)),mid=base.lerp(tip,.36);
        for(int i=0;i<5;i++){
            double a=seed*.56+TAU*i/5,b=a+TAU/5;
            Vec3 p=base.add(radial(a,radius)),q=base.add(radial(b,radius));
            Vec3 u=mid.add(radial(a+.25,radius*.85)),v=mid.add(radial(b+.25,radius*.85));
            m.quad(p,q,v,u,i%2==1?0x22345a:0x346ba8,.91,.99);
            m.quad(u,v,tip,tip,i%2==0?0x6adeff:0xb1f6ff,.93,.88);
        }
    }
    private void quake(Arc arc,double t){
        Vec3 origin=arc.from().add(0,.15,0);
        if(t<30)return;
        double f=ease(54,43,t),radius=arc.radius(t);
        for(int i=0;i<28;i++){
            double a=i*TAU/28;
            Vec3 d=radial(a,1);
            double h=sin(clamp((t-30)/23)*PI);
            spire(origin.add(d.scale(radius)),d.scale(1.22).add(0,1.35+i%4*.5,0),.62,h,i);
            double age=clamp((t-30-i%7)/16);
            if(age<=0 || age>=1)continue;
            Vec3 stone=origin.add(d.scale(2+age*11.6)).add(0,4*age*(1-age)*(2.1+i%6*.76),0);
            rock(stone,.32+i%4*.13,a+t*.12,f);
        }
    }
    private void sweep(Vec3 o,Vec3 d,double t){
        // The fist tears loose chunks of ice at the moment of contact.
        if(t<16)return;
        double spread=ease(15,23,t),fade=ease(23,19,t);
        for(int i=0;i<19;i++){
            double a=1.18*sin(2.4*i);
            Vec3 radial=d.yRot((float)a);
            Vec3 p=o.add(radial.scale(4.2+spread*(3.3+i%6))).add(0,1.4+sin(spread*PI)*(1.3+i%4),0);
            rock(p,(.26+.11*(i%4))*fade,t*.36+i,fade);
        }
    }
    private void gate(Vec3 origin,Vec3 axis,double t){
        // Short, faceted bow splinters at the string. The imperial arrow flies alone.
        Vec3 d=axis.normalize(),side=d.cross(UP).normalize();
        if(side.lengthSqr()<.01)side=new Vec3(1,0,0);
        Vec3 rise=side.cross(d);
        double fade=ease(10,3,t);
        for(int i=0;i<10;i++){
            double a=i*2.4+t*.12;
            Vec3 ray=side.scale(cos(a)).add(rise.scale(sin(a)));
            Vec3 p=origin.add(d.scale(.63+.06*t)).add(ray.scale((.23+.08*t)*(.66+i%3*.23)));
            Vec3 top=p.add(ray.scale(.27*fade));
            Vec3 l=p.add(d.scale(-.11*fade)),r=p.add(d.scale(.11*fade));
            Vec3 crest=p.add(side.scale(-.09*sin(a)*fade)).add(rise.scale(.09*cos(a)*fade));
            m.quad(top,l,p,crest,i%3==0?GOLD:ICE,fade,fade);
            m.quad(top,crest,p,r,WHITE,fade,fade);
        }
    }
    private void blade(Arc arc,double t){
        Vec3 o=arc.blade(t),d=arc.vector().normalize(),side=d.cross(UP);
        double opacity=ease(14,10,t),width=ease(-1,2,t)*1.96;
        double tilt=arc.start()%2==0?.29:-.29;
        Vec3 last=null;
        for(int i=0;i<=28;i++){
            double x=(i/14.-1)*width;
            Vec3 tip=o.add(side.scale(x)).add(d.scale(-.17*x*x)).add(0,x*tilt,0);
            if(last!=null){
                Vec3 p=last.subtract(d.scale(.49)),q=tip.subtract(d.scale(.49));
                Vec3 above=new Vec3(0,.19,0);
                m.quad(last,tip,q.add(above),p.add(above),ICE,opacity,.95*opacity);
                m.quad(last,tip,q.subtract(above),p.subtract(above),BLUE,opacity,.97*opacity);
                m.quad(p.add(above),q.add(above),q.subtract(above),p.subtract(above),GOLD,.89*opacity,.74*opacity);
            }
            last=tip;
        }
    }
    private void trap(Vec3 origin,double t){
        if(t<11)return;
        double fade=ease(29,20,t);
        for(int i=0;i<8;i++){
            double a=TAU*i/8;
            Vec3 b=origin.add(radial(a,1.86));
            spire(b,radial(a,-.67).add(0,1.29+.55*(i%3),0),.33,ease(11,15,t)*fade,i);
        }
        spire(origin,new Vec3(.12,1.34,-.15),.29,ease(11,14,t)*fade,0);
    }
}
