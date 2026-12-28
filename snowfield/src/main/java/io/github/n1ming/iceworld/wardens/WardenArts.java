package io.github.n1ming.iceworld.wardens;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import static java.lang.Math.*;

/** Local, fully animated volumes. The feet of the caster are the origin of Sentinel.pattern. */
final class WardenArts {
    private static final RenderType LIGHT=RenderType.entityTranslucentEmissive(IceWorld.id("textures/entity/regalia.png"),false);
    private static final Vec3 UP=new Vec3(0,1,0);
    private static final int WHITE=0xfffcde, SUN=0xffb32b, FLAME=0xff5218, LAVA=0x941e16, ROCK=0x35203c,
        GOLD=0xffd879, BRASS=0xa95727, PATINA=0x265260, JADE=0x39ffd0, CHARCOAL=0x1e1b32,
        PINK=0xff4caa, PLUM=0x901950, RUBY=0xf32142, LEAF=0x478248, MOSS=0xb6ff6b,
        MIST=0x75faff, VIOLET=0x935bfc, NIGHT=0x30245e;
    private static final double TAU=2*PI;
    private final VertexConsumer v;
    private final Matrix4f pose;
    private final Vec3 mark,d,side;
    private final double age,t,charge,fade,burst;
    private static final Vec3 FLOOR=new Vec3(0,.16,0);
    static void show(Sentinel mob,float partial,PoseStack poses,MultiBufferSource src){
        if(mob.castClock()==0 || mob.castId()<0 || mob.isInvisible() || !mob.isAlive() || mob.inArrival())return;
        new WardenArts(mob,partial,poses.last().pose(),src.getBuffer(LIGHT)).draw(mob.kind()*4+mob.castId());
    }
    private WardenArts(Sentinel mob,float partial,Matrix4f pose,VertexConsumer consumer){
        this.pose=pose;this.v=consumer;
        int clock=mob.castClock();
        age=(clock>0?-clock:10+clock)+partial;
        t=mob.tickCount+partial;
        charge=clock>0?mob.castProgress():1;
        fade=ease(0,.16,charge)*ease(10,4,age);
        burst=ease(-2,2,age);
        mark=mob.castDelta();
        d=mark.normalize();side=new Vec3(d.z,0,-d.x);
    }
    private static double clamp(double t){return max(0,min(1,t));}
    private static double ease(double a,double b,double t){double f=clamp((t-a)/(b-a));return f*f*(3-2*f);}
    private static Vec3 radial(double a,double r){return new Vec3(r*cos(a),0,r*sin(a));}
    private void vertex(Vec3 point,int color,double alpha){
        v.vertex(pose,(float)point.x,(float)point.y,(float)point.z)
            .color((color>>16)&255,(color>>8)&255,color&255,(int)(255*clamp(alpha*fade)))
            .uv(24.5f/128,24.5f/64).overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(LightTexture.FULL_BRIGHT).normal(0,1,0).endVertex();
    }
    private void quad(Vec3 a,Vec3 b,Vec3 c,Vec3 e,int color,double alpha,double beta){
        vertex(a,color,alpha);vertex(b,color,alpha);vertex(c,color,beta);vertex(e,color,beta);
    }
    private void tube(Vec3 base,Vec3 tip,double r,double q,int dark,int light,double opacity,int n){
        Vec3 axis=tip.subtract(base).normalize();
        if(axis.lengthSqr()<.01)return;
        Vec3 right=axis.cross(abs(axis.y)>.92?new Vec3(1,0,0):UP).normalize(),up=right.cross(axis);
        Vec3 last=right;
        for(int i=1;i<=n;i++){
            Vec3 p=right.scale(cos(i*TAU/n)).add(up.scale(sin(i*TAU/n)));
            Vec3 a=base.add(last.scale(r)),b=base.add(p.scale(r));
            Vec3 c=tip.add(p.scale(q)),e=tip.add(last.scale(q));
            quad(a,b,c,e,i%3==1?light:dark,opacity,opacity);
            if(q>.04)quad(e,c,tip,tip,light,opacity,opacity);
            last=p;
        }
    }
    private void spike(Vec3 p,Vec3 z,double width,int tint,int high){
        tube(p,z,width,0,tint,high,.97,5);
    }
    private void orb(Vec3 at,double r,int dark,int light){
        spike(at,at.add(0,r,0),r,dark,light);
        spike(at,at.add(0,-r,0),r,light,dark);
    }
    private void draw(int id){
        if(fade<=.01)return;
        switch(id){
            case 0->breath(); case 1->rift(); case 2->tail(); case 3->volcano();
            case 4->pendulum(); case 5->deathKnell(); case 6->requiem(); case 7->execution();
            case 8->garden(); case 9->roots(); case 10->harvest(); case 11->twins();
            case 12->cocoon(); case 13->web(); case 14->threads(); case 15->ambush();
        }
    }

    private void breath(){
        Vec3 jaw=d.scale(5.4).add(0,4.3,0);
        double heat=ease(.1,.81,charge);
        orb(jaw,.27+heat*.91,LAVA,SUN);
        for(int j=1;j<=7;j++){
            Vec3 center=d.scale(j*2.8);
            if(age< -6 || j>7*ease(-6,0,age))continue;
            Vec3 mid=center.add(0,(7-j)*.42+1,0);
            for(int i=0;i<7;i++){
                double a=TAU*i/7+t*.17;
                Vec3 ray=side.scale(cos(a)).add(UP.scale(sin(a)));
                Vec3 p=mid.add(ray.scale((1+.38*j)*(.35+.61*heat)));
                Vec3 head=p.add(d.scale(1.95+burst*1.6)).add(0,.74*sin(a+t*.16),0);
                spike(p,head,(.13+heat*.38)*(1+.25*burst),FLAME,i%2==0?SUN:LAVA);
            }
        }
    }
    private void rift(){
        for(int k=-1;k<=1;k++){
            Vec3 mid=d.scale(7).add(side.scale(6*k));
            if(age<0)continue;
            for(int i=0;i<15;i++){
                Vec3 p=mid.add(d.scale(-14+i*2)).add(side.scale(.61*sin(i*4+k))).add(FLOOR);
                double h=ease(-.4,1.6+(i%3)*.3,age);
                if(h>.02){
                    Vec3 z=p.add(d.scale(.76)).add(0,h*(.84+burst*(2.7+i%4)),0);
                    spike(p,z,.82*h,ROCK,i%2==0?LAVA:FLAME);
                }
            }
        }
    }
    private void tail(){
        double a=atan2(d.z,d.x)+PI+charge*TAU+t*.023;
        for(int tail=0;tail<2;tail++){
            Vec3 prev=radial(a+tail*PI,4.3).add(0,1,0);
            for(int i=1;i<=21;i++){
                double angle=a+tail*PI-i*.093,r=4.3+i*.46;
                Vec3 p=radial(angle,r).add(0,1.14+.61*cos(angle*3),0);
                tube(prev,p,.76-i*.023,.74-i*.023,tail==0?ROCK:LAVA,FLAME,tail==0?.98:.65,6);
                spike(p,p.add(radial(angle,.64)).add(0,1+i*.048,0),.4,FLAME,SUN);
                prev=p;
            }
        }
    }
    private void volcano(){
        for(int i=-1;i<5;i++){
            Vec3 at=i<0?mark:mark.add(d.yRot(i*1.256637f).scale(7));
            double r=i<0?4.5:2.1,fall=ease(-19,0,age),size=i<0?2.27:1.08;
            Vec3 rock=at.add(0,(i<0?13:9.8+sin(i*4))*(1-fall)+size*.44,0);
            if(age<1){
                orb(rock,size*ease(0,.29,charge),ROCK,LAVA);
                for(int j=0;j<9;j++){
                    double a=TAU*j/9+t*.12;
                    Vec3 ember=rock.add(radial(a,size*.89)).add(0,.23*size*sin(j*4),0);
                    spike(ember,ember.add(0,size*(.7+fall+.61*cos(j)),0),size*.22,FLAME,SUN);
                }
            }
            if(age>=0)for(int j=0;j<7;j++){
                Vec3 dir=radial(TAU*j/7,1);
                spike(at.add(dir.scale(.36)),at.add(dir.scale(r*ease(-1,6,age))).add(0,(2+j%3)*burst,0),size*.32,LAVA,SUN);
            }
        }
    }

    private void chain(Vec3 a,Vec3 b,double r){
        Vec3 axis=b.subtract(a).normalize();
        Vec3 right=axis.cross(abs(axis.y)>.92?d:UP).normalize(),across=right.cross(axis);
        int count=(int)max(1,min(23,a.distanceTo(b)/(r*2.2)));
        for(int j=0;j<count;j++){
            Vec3 x=(j%2==0?right:across).scale(r*.69);
            Vec3 start=a.lerp(b,j/(double)count),end=a.lerp(b,(j+1.)/count);
            Vec3 left=start.add(x),other=end.add(x),p=start.subtract(x),q=end.subtract(x);
            tube(left,other,r*.25,r*.25,CHARCOAL,PATINA,1,4);
            tube(p,q,r*.25,r*.25,CHARCOAL,PATINA,1,4);
            tube(left,p,r*.27,r*.27,BRASS,GOLD,1,4);
            tube(q,other,r*.27,r*.27,BRASS,GOLD,1,4);
        }
    }
    /** Profile of a bronze bell, with an articulated clapper and two engraved bands. */
    private void bell(Vec3 foot,double scale,double swing){
        double[] y={0,.21,.41,.82,1.81,2.35,2.66,2.79},r={1.29,1.29,1.13,.95,.81,.75,.48,.12};
        int count=16;
        for(int j=1;j<y.length;j++)for(int i=0;i<count;i++){
            double a=TAU*i/count,b=TAU*(i+1)/count;
            Vec3 p=foot.add(radial(a,r[j-1]*scale)).add(0,y[j-1]*scale,0);
            Vec3 q=foot.add(radial(b,r[j-1]*scale)).add(0,y[j-1]*scale,0);
            Vec3 u=foot.add(radial(a,r[j]*scale)).add(0,y[j]*scale,0);
            Vec3 v=foot.add(radial(b,r[j]*scale)).add(0,y[j]*scale,0);
            int tint=j==1 || j==5 ? (i%3==0?GOLD:BRASS) : (i%3==0?PATINA:CHARCOAL);
            quad(p,q,v,u,tint,.95,.98);
            if(j==4 && i%2==0){
                Vec3 center=p.lerp(u,.45);
                orb(center,.14*scale,JADE,WHITE);
            }
        }
        Vec3 clapper=foot.add(0,-.25*scale,0).add(d.scale(swing*scale*.43));
        tube(foot.add(0,.8*scale,0),clapper,.12*scale,.12*scale,PATINA,GOLD,1,7);
        orb(clapper,.31*scale,BRASS,GOLD);
    }
    private void pendulum(){
        Vec3 base=d.scale(5);
        double sweep=ease(-21,7,age),a=-1.02+sweep*2.04;
        Vec3 hook=base.add(0,19,0);
        Vec3 head=hook.add(d.scale(16.9*sin(a))).add(0,-16.9*cos(a),0);
        chain(hook,head.add(0,1.75,0),.52);
        orb(head,2.55,BRASS,CHARCOAL);
        for(int i=0;i<10;i++){
            Vec3 ray=radial(i*TAU/10+t*.112,1);
            spike(head.add(ray.scale(1.64)),head.add(ray.scale(3.57)),.71,PATINA,GOLD);
        }
        if(age>=0){
            for(int i=0;i<14;i++){
                Vec3 v=radial(i*2.4,burst*(1.2+i%4));
                Vec3 chip=base.add(v).add(0,.6+sin(PI*age/10.)*(1+i%3),0);
                orb(chip,.15+.1*(i%4),BRASS,JADE);
            }
        }
    }
    private void deathKnell(){
        double fall=ease(-17,0,age);
        Vec3 foot=d.scale(5.1).add(0,11.8-11.27*fall,0);
        bell(foot,2.85,cos(t*.33));
        chain(foot.add(0,7.84,0),foot.add(0,10.85,0),.42);
        if(age>=0){
            // Rock chips kicked up by the impact, dispersed with unequal speeds.
            for(int i=0;i<26;i++){
                double step=clamp(age/10.);
                Vec3 p=foot.add(radial(i*2.4,3+step*(2+i%9)));
                Vec3 chip=p.add(0,sin(step*PI)*(1+i%6),0);
                orb(chip,.17+.08*(i%5),PATINA,GOLD);
            }
        }
    }
    private void requiem(){
        for(int i=0;i<8;i++){
            double a=TAU*i/8+t*.022;
            Vec3 o=radial(a,16).add(0,2.6+sin(2*a)+3*(1-charge),0);
            bell(o,1.16,cos(a+t*.25));
            if(age>=0)for(int j=0;j<3;j++){
                double a2=a+TAU*j/3;
                Vec3 core=o.add(radial(a2,.83+burst*1.42)).add(0,-1.1+sin(t*.4+j),0);
                orb(core,.32,BRASS,JADE);
            }
        }
    }
    private void execution(){
        for(int k=0;k<2;k++){
            Vec3 axis=k==0?d:side;
            double h=10.3*(1-ease(-14,0,age))+.26;
            for(int sign=-1;sign<=1;sign+=2){
                Vec3 end=mark.add(axis.scale(sign*17)).add(0,h,0);
                chain(end,end.add(0,8.2,0),.39);
                orb(end,1.31,BRASS,GOLD);
                if(age>=0)for(int i=1;i<=6;i++){
                    Vec3 p=mark.add(axis.scale(sign*i*2.8)).add(d.scale(.63*sin(i*5))).add(0,h,0);
                    spike(p,p.add(0,(2.8+i%3)*burst,0),.82,PATINA,JADE);
                }
            }
        }
        bell(mark.add(0,12*(1-ease(-17,0,age))+.77,0),1.64,0);
    }

    // The poison roses unfold from the same stalk in two staggered rows, then snap shut.
    private void rose(Vec3 foot,double size,double phase,boolean hungry){
        double open=ease(.16,.91,charge)*(.28+.72*ease(5,0,age));
        double grow=ease(.02,.59,charge);
        double twist=t*.028+phase;
        Vec3 heart=foot.add(0,(1.03+.14*sin(t*.13+phase))*size*grow,0);
        tube(foot,heart,.21*size,.16*size,LEAF,MOSS,.97,7);
        for(int k=0;k<2;k++){
            double length=size*(k==0?.87:.65)*grow;
            for(int i=0;i<7;i++){
                double a=TAU*(i+.5*k)/7+twist;
                Vec3 out=radial(a,1),across=radial(a+PI/2,1);
                double angle=(1.45-.26*k)*open+.16;
                Vec3 base=heart.add(out.scale(size*.085));
                Vec3 tip=base.add(out.scale(length*sin(angle))).add(0,length*(cos(angle)-.45*open),0);
                Vec3 mid=base.lerp(tip,.58).add(out.scale(size*.126)).add(0,-size*.12,0);
                Vec3 l=mid.add(across.scale(length*.31)),r=mid.subtract(across.scale(length*.31));
                Vec3 ridge=mid.add(0,size*.1,0);
                quad(base,l,tip,ridge,k==0?PLUM:RUBY,.98,.94);
                quad(base,ridge,tip,r,k==0?RUBY:PINK,.95,.98);
                if(hungry && k==0){
                    Vec3 jaw=heart.add(out.scale(size*.39));
                    Vec3 edge=jaw.add(out.scale(size*(.34*open-.17))).add(0,size*(.6-.3*open),0);
                    spike(jaw,edge,.097*size,WHITE,MOSS);
                }
            }
        }
        orb(heart.add(0,.08*size,0),size*.25,PLUM,MOSS);
        for(int i=0;i<5;i++){
            Vec3 u=radial(i*TAU/5-t*.12,size*(.21+.32*burst));
            orb(heart.add(u).add(0,size*(.33+.24*cos(i+t*.22)+.46*burst),0),size*.057,WHITE,MOSS);
        }
    }
    private void garden(){
        rose(mark,3.35,0,true);
        for(int i=0;i<7;i++){
            Vec3 root=mark.add(d.yRot(i*.897598f).scale(6));
            rose(root,1.94,i*2.4,false);
        }
    }
    private void vine(Vec3 a,Vec3 b,double phase){
        Vec3 forward=b.subtract(a).normalize(),x=forward.cross(UP);
        Vec3 prev=a;
        for(int i=1;i<=20;i++){
            double f=i/20.*ease(-6,0,age),twist=phase+f*PI*3-t*.11;
            Vec3 p=a.lerp(b,f).add(x.scale(.68*sin(twist))).add(0,.63+.37*cos(twist)+1.91*burst,0);
            tube(prev,p,.19,.18,LEAF,PLUM,.97,6);
            if(i%2==1){
                spike(p,p.add(x.scale(.86*cos(twist))).add(0,1.11+.62*sin(twist),0),.2,PLUM,PINK);
                orb(p,.29,PINK,RUBY);
            }
            prev=p;
        }
    }
    private void roots(){
        if(age< -6)return;
        for(int i=-1;i<=1;i++){
            Vec3 dir=d.yRot(i*.56f);
            vine(FLOOR,dir.scale(22),i*4);
            vine(FLOOR,dir.scale(22),i*4+PI);
        }
    }
    private void harvest(){
        for(int i=0;i<12;i++){
            double a=i*TAU/12+t*.034;
            Vec3 o=radial(a,15);
            Vec3 prev=o;
            for(int j=1;j<=14;j++){
                double f=j/14.;
                Vec3 point=radial(a+f*1.53,15-10*f).add(0,.36+f*2.1+2*burst*sin(PI*f),0);
                tube(prev,point,.15,.14,PLUM,LEAF,.95,4);
                if(j%2==0)spike(point,point.add(0,1.13,0),.17,RUBY,PINK);
                prev=point;
            }
            Vec3 seed=radial(a+burst*1.5,15-13*burst).add(0,1.3+.7*cos(a*4),0);
            orb(seed,.54,RUBY,PINK);
        }
    }
    private void twins(){
        for(int i=-1;i<=1;i++){
            Vec3 base=mark.scale(i);
            double r=i==0?6:4.4;
            if(i!=0)rose(base,3.84,i*PI,true);
            for(int j=0;j<10;j++){
                double a=j*TAU/10;
                Vec3 prev=base.add(radial(a,r));
                for(int k=1;k<=6;k++){
                    double f=k/6.*ease(.12,.84,charge);
                    Vec3 p=base.add(radial(a+f*.79,r*(1-.49*f*burst))).add(0,f*(3.5+burst*2.42),0);
                    tube(prev,p,.23,.18,PLUM,LEAF,.95,4);
                    if(k%2==0)spike(p,p.add(radial(a,-.72)).add(0,.66,0),.19,RUBY,PINK);
                    prev=p;
                }
            }
        }
    }

    private void prism(Vec3 base,Vec3 vector,double width){
        Vec3 mid=base.add(vector.scale(.32));
        spike(mid,base,width,NIGHT,VIOLET);
        spike(mid,base.add(vector),width,VIOLET,MIST);
    }
    private void cocoon(){
        double tension=ease(.05,.96,charge),turn=t*.024;
        Vec3[] previous=new Vec3[14];
        for(int j=0;j<=10;j++){
            double f=j/10.*tension;
            double r=(4.81-3.6*f*f+.64*sin(f*PI))*(1-.63*burst);
            double h=8.16*f;
            Vec3 first=null,last=null,prior=null,firstPrior=null;
            for(int i=0;i<14;i++){
                double a=i*TAU/14+turn+1.47*f;
                Vec3 node=mark.add(radial(a,r)).add(0,h,0);
                if(i==0){first=node;firstPrior=previous[0];}
                if(i>0 && j>0)quad(prior,previous[i],node,last,
                        (i+j)%3==0?VIOLET:MIST,.21,.33);
                if(j%3==0 && i%2==0)orb(node,.22,MIST,WHITE);
                if(j==0)prism(node,radial(a,-1.2).add(0,2.9*charge,0),.47);
                prior=previous[i];previous[i]=node;last=node;
            }
            if(j>0)quad(prior,firstPrior,first,last,VIOLET,.21,.33);
        }
        for(int i=0;i<7;i++){
            Vec3 p=mark.add(radial(turn+i*TAU/7,1.86)).add(0,8.64*tension,0);
            prism(p,p.subtract(mark).multiply(.36,0,.36).add(0,1.24,0),.28);
        }
    }
    private void web(){
        // Gem clusters unfold in midair and bite into the ground. The binding
        // web blocks are placed by BattleFloor, with no grid drawn underfoot.
        double fall=ease(-12,0,age);
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){
            double spin=x*2.4+z*.71+t*.091;
            Vec3 base=mark.add(d.scale(6*x)).add(side.scale(6*z));
            Vec3 core=base.add(0,(1-fall)*(6+.8*sin(spin))+1.7,0);
            double size=ease(.1,.54,charge);
            orb(core,(.47+.57*burst)*size,NIGHT,MIST);
            for(int i=0;i<5;i++){
                Vec3 arm=radial(spin+TAU*i/5,(.91+.33*burst)*size);
                Vec3 p=core.add(arm);
                Vec3 tip=arm.scale(.54).add(0,size*(1.91+.6*sin(spin+i)),0);
                prism(p,tip,.43*size);
                prism(p,arm.scale(-.89).add(0,-1.69*size,0),.34*size);
            }
            if(age>=0)prism(base,new Vec3(0,4.2*burst,0),.73);
        }
    }
    private void threads(){
        // Droplets spool around the spinnerets and snap back on release.
        for(int j=0;j<8;j++){
            double a=t*.12+j*TAU/8;
            double radius=3.95+1.1*charge;
            Vec3 at=radial(a,radius).add(0,2.1+cos(a*2),0);
            if(age>=0){
                Vec3 outer=d.yRot((float)(j*PI/4)).scale(18.7);
                at=outer.scale(1-.87*ease(0,8,age)).add(0,1.9+.98*sin(a+age*.29),0);
            }
            orb(at,.37+.21*charge,NIGHT,MIST);
            for(int i=0;i<4;i++){
                Vec3 petal=radial(a+TAU*i/4,.8);
                prism(at,petal.add(0,i%2==1?1.19:-1.19,0),.34);
            }
        }
    }
    private void ambush(){
        for(int j=0;j<12;j++){
            double a=j*TAU/12+t*.017;
            Vec3 p=mark.add(radial(a,10));
            double h=(4.4+.93*cos(a*4))*ease(.03,.74,charge);
            Vec3 rim=radial(a+PI/2,1.59);
            Vec3 top=p.add(0,h,0).add(radial(a,-1.93*burst));
            Vec3 l=p.lerp(top,.5).subtract(rim),r=p.lerp(top,.5).add(rim);
            Vec3 facet=p.lerp(top,.5).add(radial(a,-.71));
            quad(p,l,top,facet,NIGHT,.65,.73);
            quad(p,facet,top,r,VIOLET,.47,.74);
            prism(top,radial(a,-1.14).add(0,1.51,0),.36);
        }
        prism(mark.add(0,9*(1-ease(-13,0,age)),0),new Vec3(0,6,0),1.67);
    }
}

