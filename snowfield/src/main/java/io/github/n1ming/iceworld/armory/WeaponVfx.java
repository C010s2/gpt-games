package io.github.n1ming.iceworld.armory;

import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import java.util.*;
import static java.lang.Math.*;

@Mod.EventBusSubscriber(modid=IceWorld.ID,value=Dist.CLIENT)
public final class WeaponVfx {
    private static final Vec3 UP=new Vec3(0,1,0), X=new Vec3(1,0,0), Z=new Vec3(0,0,1);
    private static final double TURN=2*PI;
    private static final int WHITE=0xe4ffff;
    // Alpha blending preserves saturated edges even against sunlit snow.
    private static final RenderType LIGHT=RenderType.entityTranslucentEmissive(
            IceWorld.id("textures/entity/regalia.png"),false);
    private static final List<Pulse> live=new ArrayList<>();
    private static ClientLevel level;
    private record Pulse(Flash flash,long born) {}

    static void add(Flash flash) {
        update();
        if(level==null)return;
        if(live.size()>=48)live.remove(0);
        live.add(new Pulse(flash,level.getGameTime()));
    }

    private static void update() {
        var scene=Minecraft.getInstance().level;
        if(scene!=level){live.clear();level=scene;}
    }

    @SubscribeEvent public static void render(RenderLevelStageEvent e) {
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        update();
        if(level==null)return;
        var src=Minecraft.getInstance().renderBuffers().bufferSource();
        Vec3 eye=e.getCamera().getPosition();
        var mesh=new Mesh(src.getBuffer(LIGHT),e.getPoseStack().last().pose(),eye);
        var mc=Minecraft.getInstance();
        for(Player player:level.players()){
            if(player.isInvisible() || player.distanceToSqr(eye)>36*36 ||
                    player==mc.player && mc.options.getCameraType().isFirstPerson())continue;
            if(!(player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ArmorItem chest))continue;
            var material=chest.getMaterial();
            if(material!=Armory.ForgeSet.EMBER && material!=Armory.ForgeSet.LUNAR)continue;
            boolean complete=true;
            for(var item:player.getArmorSlots()) {
                if(!(item.getItem() instanceof ArmorItem part) || part.getMaterial()!=material){complete=false;break;}
            }
            if(complete)mesh.aura(player.getPosition(e.getPartialTick()),player.tickCount+e.getPartialTick(),material==Armory.ForgeSet.EMBER);
        }
        for(var it=live.iterator();it.hasNext();) {
            Pulse pulse=it.next();
            Flash f=pulse.flash;
            double t=(level.getGameTime()-pulse.born+e.getPartialTick())/(f.melee()?9.:20.);
            if(t<0 || t>=1){it.remove();continue;}
            if(eye.distanceToSqr(f.at())<90*90)mesh.draw(f,t);
        }
        src.endBatch(LIGHT);
    }

    private record Mesh(VertexConsumer v,Matrix4f pose,Vec3 eye) {
        void vertex(Vec3 p,int c,double alpha) {
            v.vertex(pose,(float)(p.x-eye.x),(float)(p.y-eye.y),(float)(p.z-eye.z))
                .color(c>>16&255,c>>8&255,c&255,(int)(255*max(0,min(1,alpha))))
                .uv(24.5f/128,24.5f/64).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(0,1,0).endVertex();
        }
        void line(Vec3 p,Vec3 q,double w,int c,double a) {
            Vec3 h=eye.subtract(p).cross(q.subtract(p)).normalize().scale(w);
            vertex(p.add(h),c,a);vertex(p.subtract(h),c,a);vertex(q.subtract(h),c,a);vertex(q.add(h),c,a);
        }
        void ray(Vec3 p,Vec3 q,double w,int c,double a) {
            line(p,q,w*2.7,c,a*.15);line(p,q,w*1.18,shade(c),a*.81);
            line(p,q,w*.82,c,a);line(p,q,w*.24,WHITE,a*.86);
        }
        int shade(int c){return ((c&0xfcfcfc)>>>2)+0x140f29;}
        Vec3 unit(Vec3 u,Vec3 v,double a){return u.scale(cos(a)).add(v.scale(sin(a)));}
        void arc(Vec3 o,Vec3 u,Vec3 v,double r,double a,double length,double width,int c,double fade) {
            int n=(int)ceil(abs(length)*6);
            Vec3 prev=o.add(unit(u,v,a).scale(r));
            for(int i=1;i<=n;i++){
                double t=i/(double)n;
                Vec3 next=o.add(unit(u,v,a+length*t).scale(r));
                ray(prev,next,width*(abs(length)>=TURN?1:sin(PI*(i-.5)/n)),c,fade);
                prev=next;
            }
        }
        void spike(Vec3 p,Vec3 tip,double r,int c,double a) {
            Vec3 axis=tip.subtract(p).normalize(),u=axis.cross(abs(axis.y)>.9?Z:UP).normalize(),w=axis.cross(u);
            Vec3 mid=p.lerp(tip,.28);
            for(int i=0;i<4;i++) {
                Vec3 left=mid.add(unit(u,w,i*PI/2).scale(r));
                Vec3 right=mid.add(unit(u,w,(i+1)*PI/2).scale(r));
                vertex(p,shade(c),.25*a);vertex(left,i%2==0?shade(c):c,.9*a);
                vertex(tip,c,.91*a);vertex(right,c,.5*a);
                line(left,tip,r*.08,i%2==0?WHITE:shade(c),.92*a);
            }
        }
        // A fan of recurved, gilt-edged pinions a short distance ahead of the caster.
        // The gap between the two fans leaves the target visible in first person.
        void phoenix(Vec3 o,Vec3 dir,Vec3 right,double t,double s,double a){
            Vec3 anchor=o.add(dir.scale(2.62+.75*t)).add(0,.49+.34*t,0);
            for(int sign:new int[]{-1,1}){
                Vec3 side=right.scale(sign);
                Vec3 root=anchor.add(side.scale(.56));
                Vec3 elbow=root.add(side.scale(.68*s)).add(0,.52*s,0);
                ray(root,elbow,.065,0xe33b38,a);
                for(int i=0;i<9;i++){
                    double q=i/8.;
                    Vec3 stem=elbow.lerp(root,q);
                    Vec3 tip=stem.add(side.scale(s*(1.85-.94*q))).add(dir.scale(.42*q))
                            .add(0,s*(1.44-2*q+.24*sin(8*t+q)),0);
                    Vec3 bend=stem.lerp(tip,.58).add(0,-.17,0);
                    Vec3 h=UP.scale(.108*s);
                    int warm=i%2==0?0xff7920:0xffc335;
                    vertex(stem,0xb81b58,a*.55);vertex(bend.add(h),warm,a);
                    vertex(tip,0xffd14f,a);vertex(bend.subtract(h),0xea2241,a);
                    line(bend.add(h),tip,.027,0xbb1647,a);
                    line(stem,bend,.016,WHITE,.8*a);
                    Vec3 spark=tip.add(0,t*.74,0).add(side.scale(.21+.09*sin(i)));
                    spike(spark,spark.add(0,.18,0),.046,warm,a);
                }
            }
        }
        void aura(Vec3 base,double ticks,boolean fire) {
            if(fire) {
                for(int i=0;i<9;i++){
                    double t=(ticks/37.+i/9.)%1;
                    Vec3 d=unit(X,Z,TURN*i/9+t);
                    Vec3 p=base.add(d.scale(.5+.16*t)).add(0,1.68*t,0);
                    spike(p,p.add(0,.12+.14*t,0),.027,i%2==0?0xff5424:0xffbb53,.82*sin(t*PI));
                }
            } else {
                Vec3 origin=base.add(0,1.13,0),slope=new Vec3(0,.39,.92);
                for(int side:new int[]{-1,1}){
                    double t=ticks*.051+side*PI*.5;
                    Vec3 star=origin.add(unit(X,slope,t).scale(.74));
                    arc(origin,X,slope,.74,t-1.72,1.72,.012,0x785bfa,.52);
                    spike(star.add(0,-.117,0),star.add(0,.129,0),.057,0xaacaff,.91);
                }
            }
        }
        void draw(Flash f,double t) {
            var k=f.kind();
            Vec3 o=f.at(),end=f.end(),dir=end.subtract(o).normalize();
            Vec3 right=dir.cross(abs(dir.y)>.98?Z:UP).normalize(),up=right.cross(dir);
            int c=switch(k){
                case GLACIER->0x00c6f5;case FANG->0x5481fb;case CHIME->0x24dcd7;
                case DISC->0xffae14;case MOON->0xad4ff3;case TIDE->0x3460ed;
                default->k.rgb;
            };
            double a=min(1,1.7*(1-t)),s=1-pow(1-t,3);
            if(f.melee()) {
                Vec3 slash=right.add(up.scale(.63)).normalize();
                Vec3 start=end.subtract(dir.scale(.72));
                arc(start,dir,slash,.82+s*.42,-1.8+t,2.48,.094,c,a);
                if(k==Flash.Kind.GLACIER || k==Flash.Kind.FANG || k==Flash.Kind.MOON)
                    arc(start,dir,right.subtract(up).normalize(),.81+s*.32,-.84-t,2.31,.052,WHITE,a);
                for(int j=0;j<7;j++) {
                    Vec3 v=unit(right,up,j*TURN/7);
                    spike(end.add(v.scale(.3*s)),end.add(v.scale((.6+.16*(j%3))*s)),.057,c,a);
                }
                return;
            }
            Vec3 mid=o.add(0,1,0);
            switch(k) {
                case GLACIER, FANG, AURORA, MOON -> {
                    double r=k==Flash.Kind.GLACIER?7:k==Flash.Kind.FANG?5:k==Flash.Kind.MOON?5:8;
                    double angle=k==Flash.Kind.GLACIER?1.31:k==Flash.Kind.FANG?.77:k==Flash.Kind.MOON?PI/2:PI/3;
                    double reach=r*(.15+.85*s);
                    arc(mid,dir,right,reach,-angle,angle*2,.125,c,a);
                    arc(mid.add(0,.17,0),dir,right,reach*.91,-angle,angle*2,.065,WHITE,a);
                    if(k==Flash.Kind.MOON){
                        Vec3 tilt=right.add(0,.32,0).normalize();
                        arc(mid,dir,tilt,r*(1-t),-angle,angle*2,.083,0xff297a,a);
                        for(int i=-4;i<=4;i++){
                            Vec3 d=unit(dir,tilt,i*.29+.2*sin(6*t));
                            Vec3 ember=mid.add(d.scale(r*(1-t))).add(0,.14*sin(i*2+t*9),0);
                            spike(ember,ember.subtract(d.scale(.69)),.091,0xe61557,a);
                        }
                    } else if(k==Flash.Kind.AURORA) {
                        for(int i=1;i<5;i++)arc(mid.add(0,.26*i,0),dir,right,reach-i*.2,-angle,angle*2,.055,i%2==0?0x779aff:0xb676ff,a);
                    } else {
                        int n=k==Flash.Kind.FANG?5:13;
                        for(int i=0;i<n;i++){
                            Vec3 d=unit(dir,right,angle*(2.*i/(n-1)-1));
                            Vec3 b=o.add(d.scale(reach));
                            Vec3 tip=b.add(d.scale(.57)).add(0,(1.6+.59*(i%3))*sin(PI*sqrt(t)),0);
                            spike(b,tip,.33,c,a);
                            if(k==Flash.Kind.GLACIER) {
                                Vec3 core=b.lerp(tip,.49);
                                for(int sign:new int[]{-1,1}) {
                                    Vec3 arm=core.add(right.scale(sign*.32)).add(0,.46,0);
                                    ray(core,arm,.031,0x265ee2,a);
                                    spike(arm,arm.add(0,.21,0),.072,0x35e8ff,a);
                                }
                            }
                        }
                    }
                }
                case MAGMA, QUAKE, DISC, TIDE, CHIME -> {
                    double r=switch(k){case DISC->7*s;case TIDE->8*(1-t);case CHIME->6*s;default->5*s;};
                    Vec3 base=o.add(0,.19,0);
                    arc(base,X,Z,r,0,TURN,.075,c,a);
                    for(int i=0;i<12;i++) {
                        double phase=i*TURN/12;
                        Vec3 d=unit(X,Z,phase);
                        Vec3 p=base.add(d.scale(r));
                        switch(k) {
                            case MAGMA -> {
                                Vec3 top=p.add(d.scale(.49)).add(0,sin(sqrt(t)*PI)*(i%3+1.4),0);
                                spike(p,top,.38,c,a);
                                spike(p.add(d.scale(-.31)),top.lerp(p,.26).add(d.scale(-.47)),.14,0xff9819,a);
                                ray(p,base.add(d.scale(r*.32)),.04,0xdc3821,a);
                            }
                            case QUAKE -> {
                                Vec3 kink=base.add(unit(X,Z,phase+.13).scale(r*.67));
                                ray(base.add(d.scale(r*.27)),kink,.053,c,a);
                                ray(kink,p,.035,c,a);
                            }
                            case DISC -> {
                                spike(p,p.add(d.scale(1.1)),.33,c,a);
                                Vec3 hub=p.add(0,1.16,0);
                                Vec3 tangent=d.cross(UP);
                                for(int sign:new int[]{-1,1}){
                                    Vec3 point=hub.add(tangent.scale(.38*sign));
                                    ray(point,hub.add(0,.73,0),.036,0xff7217,a);
                                    ray(point,hub.add(0,-.52,0),.036,c,a);
                                }
                            }
                            case TIDE -> {
                                Vec3 center=base.add(0,.13*i,0);
                                arc(center,X,Z,r,phase-t*5,.44,.068,c,a);
                                Vec3 last=center.add(unit(X,Z,phase-t*5+.44).scale(r));
                                for(int j=1;j<=7;j++){
                                    Vec3 q=center.add(unit(X,Z,phase-t*5+.44-.092*j).scale(r+j*.25))
                                            .add(0,-.07*j,0);
                                    ray(last,q,.047-j*.004,0x4a52f5,a*(1-j*.102));
                                    last=q;
                                }
                            }
                            case CHIME -> {
                                Vec3 q=base.add(unit(X,Z,phase+TURN*5/12).scale(r));
                                ray(p,q,.026,c,a);
                                spike(p,p.add(0,1.8*s,0),.13,c,a);
                                Vec3 bell=p.add(0,1.24*s,0);
                                arc(bell,d.cross(UP),UP,.31*s,t*3,TURN,.025,0x4978db,a);
                            }
                            default -> {}
                        }
                    }
                    if(k==Flash.Kind.DISC)arc(mid,X,Z,r*.86,0,TURN,.12,0xff8e25,a);
                }
                case PHOENIX -> phoenix(o,dir,right,t,s,a);
                case ECLIPSE, CLOUD -> {
                    for(int i=0;i<8;i++){
                        if(k==Flash.Kind.ECLIPSE) {
                            arc(mid.add(0,.16*i-.63,0),X,Z,2.35*(1-t),.7*i+t*4,3,.074,c,a);
                        } else {
                            arc(o.add(0,(i+1)*s,0),X,Z,1.86-.12*i,i-t*3,5,.055,c,a);
                        }
                    }
                }
                case RAPIER, DAWN -> {
                    double reach=k==Flash.Kind.DAWN?5:8;
                    for(int side=-1;side<=1;side++){
                        Vec3 p=mid.add(right.scale(side*.42));
                        Vec3 q=p.add(dir.scale(reach*s));
                        ray(p.lerp(q,t),q,.06,c,a);
                        if(k==Flash.Kind.RAPIER){
                            spike(q.subtract(dir),q,.2,0xffd454,a);
                            Vec3 last=q;
                            for(int i=1;i<=19;i++){
                                Vec3 spiral=unit(right,up,side*TURN/3+9*t+i*.51);
                                Vec3 next=q.lerp(p,.042*i).add(spiral.scale(.44*sin(PI*i/20)));
                                ray(last,next,.027,side==0?0xffc215:0xf02d18,a);
                                last=next;
                            }
                        }
                        else arc(q,right,up,.71,side*PI*.68+t,1.78,.08,c,a);
                    }
                }
                case SUN, ARC, LANCE -> {
                    Vec3 start=o.add(dir.scale(.48)).add(0,-.17,0);
                    if(k==Flash.Kind.ARC) {
                        Vec3 last=start;
                        for(int j=1;j<=16;j++){
                            Vec3 q=start.lerp(end,j/16.);
                            if(j<16)q=q.add(unit(right,up,j*1.9+floor(t*7)).scale(.21+.17*sin(j*4)));
                            ray(last,q,.049,c,a);last=q;
                        }
                    } else {
                        ray(start,end,.09,c,a);
                        for(int i=1;i<=5;i++)
                            arc(start.lerp(end,(i-1+s)/5),right,up,.32+.21*t,t*6+i,5.3,.041,c,a);
                    }
                    double r=k==Flash.Kind.LANCE?3.5:1.12;
                    arc(end,right,up,r*s,0,TURN,.06,c,a);
                    for(int i=0;i<9;i++) {
                        Vec3 d=unit(right,up,TURN*i/9+t);
                        spike(end,end.add(d.scale(r*s)),.13,c,a);
                    }
                }
            }
        }
    }
}
