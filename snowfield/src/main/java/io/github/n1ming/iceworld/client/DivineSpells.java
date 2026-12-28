package io.github.n1ming.iceworld.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.boss.DivineCast;
import io.github.n1ming.iceworld.boss.DivineCast.Spell;
import io.github.n1ming.iceworld.boss.DivineCast.Zone;
import io.github.n1ming.iceworld.boss.SnowGoddess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import static java.lang.Math.*;

/** Client particles do not generate server packets. Only physical spell forms and impacts are drawn. */
@Mod.EventBusSubscriber(modid=IceWorld.ID,value=Dist.CLIENT)
public final class DivineSpells {
    private static final RenderType LIGHT=RenderType.entityTranslucentEmissive(IceWorld.id("textures/entity/regalia.png"),false);
    private static final int WHITE=0xf1feff, SAFE=0x36ff9f;
    private static final Vec3 UP=new Vec3(0,1,0);
    private static final double TURN=2*PI;
    private static Vec3 radial(double a,double r){return new Vec3(cos(a)*r,0,sin(a)*r);}
    private static boolean visible(SnowGoddess g,Vec3 eye){
        return g.isAlive() && !g.isInvisible() && eye.distanceToSqr(g.position())<116*116;
    }

    @SubscribeEvent public static void particles(LivingEvent.LivingTickEvent event){
        if(!(event.getEntity() instanceof SnowGoddess g) || !(g.level() instanceof ClientLevel world)
                || !visible(g,Minecraft.getInstance().gameRenderer.getMainCamera().getPosition())
                || g.transforming() || g.inArrival())return;
        var cast=g.currentCast();
        double t=g.tickCount*.093;
        var rng=world.random;
        int color=cast==null?(g.eclipse()?0xca61ff:0x60d8ff):cast.spell().rgb;
        int detail=Minecraft.getInstance().options.particles().get().getId();
        var dust=new DustParticleOptions(new Vector3f((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f),.78f);
        int count=(cast==null?(g.divine()?3:1):5)>>detail;
        for(int j=0;j<count;j++){
            double a=t+j*2.4;
            double u=rng.nextDouble(),r=.53+.39*u;
            Vec3 at=g.position().add(radial(a,r)).add(0,u*g.getBbHeight(),0);
            world.addParticle(j%3==0?ParticleTypes.SNOWFLAKE:dust,true,at.x,at.y,at.z,-sin(a)*.04,.036,cos(a)*.04);
        }
        if(cast==null)return;
        int clock=g.spellTicks();
        if(FrostArts.supports(cast.spell())){
            FrostArts.particles(world,g,cast,clock,detail,dust);
            return;
        }

        int n=cast.zones().size();
        for(var z:cast.zones()){
            int age=clock-cast.windup()-z.delay();
            if(age>13)continue;
            // No particle contours, lock indicators or path tracers.
            if(age>=0 && age<9 && !z.refuge()){
                int spray=(age<=2?76:27)>>detail;
                for(int j=0;j<spray/n;j++){
                    double a=TURN*rng.nextDouble();
                    Vec3 p=z.lane()?z.from().lerp(z.to(),rng.nextDouble()).add(radial(a,z.radius()*rng.nextDouble()))
                          :z.from().add(radial(a,sqrt(Mth.lerp(rng.nextDouble(),z.inner()*z.inner(),z.radius()*z.radius()))));
                    world.addParticle(j%4==0?ParticleTypes.SNOWFLAKE:dust,true,p.x,p.y+.24,p.z,
                            .18*cos(a),.15+rng.nextDouble()*.51,.18*sin(a));
                }
            }
            if(cast.spell()==Spell.COMETS && age<0){
                Vec3 p=z.from().add(-age*.27,-age*.63,age*.15);
                for(int i=0;i<(7>>detail);i++)world.addParticle(ParticleTypes.END_ROD,true,p.x+rng.nextGaussian(),p.y,p.z+rng.nextGaussian(),.17,.54,-.11);
            }
        }
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        var mc=Minecraft.getInstance();
        if(mc.level==null)return;
        var eye=event.getCamera().getPosition();
        var src=mc.renderBuffers().bufferSource();
        Mesh mesh=null;
        for(var mob:mc.level.entitiesForRendering()){
            if(!(mob instanceof SnowGoddess g) || g.currentCast()==null || !visible(g,eye))continue;
            if(mesh==null)mesh=new Mesh(src.getBuffer(LIGHT),event.getPoseStack().last().pose(),eye);
            var cast=g.currentCast();
            float partial=mc.isPaused()?0:event.getPartialTick();
            if(FrostArts.supports(cast.spell())){
                FrostArts.draw(mesh,g,cast,partial,mc.options.particles().get().getId());
            }else mesh.draw(cast,g.spellTicks()+partial);
        }
        if(mesh==null)return;
        // Keep the high falling blades and the two refuge crystals legible in local whiteout.
        float fogEnd=RenderSystem.getShaderFogEnd();
        boolean glow=Blizzard.whiteout(event.getCamera());
        try {
            if(glow)RenderSystem.setShaderFogEnd(max(fogEnd,82f));
            src.endBatch(LIGHT);
        } finally {
            if(glow)RenderSystem.setShaderFogEnd(fogEnd);
        }
    }
    record Mesh(VertexConsumer v,Matrix4f pose,Vec3 eye){
        void vertex(Vec3 p,int c,double a){
            v.vertex(pose,(float)(p.x-eye.x),(float)(p.y-eye.y),(float)(p.z-eye.z))
                .color(c>>16&255,c>>8&255,c&255,(int)(255*min(1,max(a,0))))
                .uv(24.5f/128,24.5f/64).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(0,1,0).endVertex();
        }
        void quad(Vec3 p,Vec3 q,Vec3 r,Vec3 s,int color,double alpha,double beta){
            vertex(p,color,alpha);vertex(q,color,alpha);vertex(r,color,beta);vertex(s,color,beta);
        }
        void beam(Vec3 p,Vec3 q,double r,int c,double a){
            Vec3 h=eye.subtract(p).cross(q.subtract(p)).normalize().scale(r);
            quad(p.add(h),q.add(h),q.subtract(h),p.subtract(h),c,a,a);
            h=h.scale(2.7);
            quad(p.add(h),q.add(h),q.subtract(h),p.subtract(h),c,.23*a,.23*a);
        }
        void crystal(Vec3 base,Vec3 tip,double width,int color,double alpha){
            Vec3 mid=base.lerp(tip,.31);
            for(int i=0;i<5;i++){
                Vec3 p=mid.add(radial(TURN*i/5,width)),q=mid.add(radial(TURN*(i+1)/5,width));
                quad(p,q,tip,tip,i%2==0?color:0x394a93,.84*alpha,.35*alpha);
                quad(p,q,base,base,color,.83*alpha,.21*alpha);
                beam(p,tip,width*.045,WHITE,alpha);
            }
        }
        void draw(DivineCast cast,double clock){
            int c=cast.spell().rgb;
            for(var z:cast.zones()){
                double age=clock-cast.windup()-z.delay();
                if(age>=18)continue;
                double fade=age<=0?1:1-age/18;
                Vec3 o=z.from().add(0,.18,0);
                if(z.refuge()){
                    // A free-standing sanctuary. No circle on the ground.
                    Vec3 heart=o.add(0,1.32+.21*sin(clock*.13),0);
                    crystal(heart,heart.add(0,5.1,0),1.21,SAFE,fade);
                    for(int k=0;k<5;k++){
                        Vec3 p=heart.add(radial(clock*.057+TURN*k/5,1.57));
                        crystal(p,p.add(0,1.6,0),.38,SAFE,fade);
                    }
                    continue;
                }
                if(age<0){
                    if(cast.spell()==Spell.COMETS){
                        Vec3 p=o.add(-age*.27,-age*.63,age*.15);
                        crystal(p,p.add(1.8,5,-.91),1.83,c,fade);
                    }
                    continue;
                }
                double rise=sin(PI*sqrt(age/18));
                if(z.lane()){
                    var d=z.to().subtract(z.from()).normalize();
                    for(int i=0;i<11;i++){
                        // Broken ice erupts after contact, never a continuous beam.
                        var p=o.lerp(z.to(),(i+.5)/11.).add(radial(i*2.4,1.1));
                        crystal(p,p.add(d.scale(.54)).add(0,rise*(1.6+1.15*(i%3)),0),.46+.13*(i%3),c,fade);
                    }
                }else{
                    int count=cast.spell()==Spell.AVALANCHE?27:15;
                    for(int i=0;i<count;i++){
                        double a=i*2.39996;
                        double r=z.inner()+(z.radius()-z.inner())*sqrt((i+.5)/count);
                        Vec3 p=o.add(radial(a,r));
                        crystal(p,p.add(radial(a,.8)).add(0,(1.2+i%4*1.2)*rise,0),.43+r*.02,c,fade);
                    }
                }
            }
            if(cast.spell()==Spell.ECLIPSE || cast.spell()==Spell.NIGHT){
                Vec3 core=cast.source().add(0,14,0);
                double close=min(1,clock/cast.windup()),alpha=min(1,(cast.duration()-clock)/18);
                for(int i=0;i<12;i++){
                    Vec3 h=core.add(radial(TURN*i/12+.046*clock,16+6*close));
                    crystal(h.add(0,3,0),h.add(0,-6,0),1.8,c,alpha);
                }
            }
        }
    }
}
