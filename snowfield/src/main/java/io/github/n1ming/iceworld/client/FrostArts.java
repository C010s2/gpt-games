package io.github.n1ming.iceworld.client;

import io.github.n1ming.iceworld.boss.DivineCast;
import io.github.n1ming.iceworld.boss.DivineCast.Spell;
import io.github.n1ming.iceworld.boss.DivineCast.Zone;
import io.github.n1ming.iceworld.boss.SnowGoddess;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

import static java.lang.Math.*;

/** The queen's four sword arts. Every cast is reconstructed from its synced clock
 * and server footprints, including for players arriving midway through a volley. */
final class FrostArts {
    private static final int ICE=0x69eeff, WHITE=0xf3ffff, LAPIS=0x3265c2, INDIGO=0x4734aa,
        MINT=0x40ffc7, GOLD=0xffc759, VIOLET=0xc286ff, ROSE=0xff84d2;
    private static final Vec3 UP=new Vec3(0,1,0);
    private static final double TAU=2*PI;
    private static Vec3 polar(double a,double r){return new Vec3(cos(a)*r,0,sin(a)*r);}
    private static double unit(double n){return max(0,min(1,n));}
    private static double ease(double a,double b,double t){
        double f=unit((t-a)/(b-a));return f*f*(3-2*f);
    }
    private static double hang(Zone z){return 10.1+1.7*(.5+.5*cos(z.from().x*3.9+z.from().z*.6));}
    private static double altitude(Zone z,double age){
        double falling=unit((age+10)/10);
        return hang(z)*(1-falling*falling)-.46*ease(0,3,age);
    }
    static boolean supports(Spell spell){
        return spell==Spell.BLIZZARD || spell==Spell.MIRRORS || spell==Spell.AEGIS || spell==Spell.DANCE;
    }
    private final DivineSpells.Mesh m;
    private final double t;
    private final int detail;
    private FrostArts(DivineSpells.Mesh mesh,double clock,int quality){
        m=mesh;t=clock;detail=quality;
    }
    static void draw(DivineSpells.Mesh mesh,SnowGoddess queen,DivineCast cast,float partial,int quality){
        Vec3 origin=queen.getPosition(partial).add(0,.99,0);
        new FrostArts(mesh,queen.spellTicks()+partial,quality).paint(queen,cast,origin,partial);
    }
    private void paint(SnowGoddess queen,DivineCast cast,Vec3 origin,float partial){
        double offset=t-cast.windup();
        if(cast.spell()==Spell.AEGIS){
            aegis(origin,offset,unit((queen.shieldFlash()-partial)/7.));
            return;
        }
        if(cast.zones().isEmpty())return;
        boolean rain=cast.spell()==Spell.BLIZZARD;
        if(rain)gather(cast.zones().get(0).from(),cast.duration());
        for(int i=0;i<cast.zones().size();i++){
            Zone z=cast.zones().get(i);
            double age=offset-z.delay();
            if(age>=17)continue;
            if(rain){
                // Do not reveal or clutter the floor with future volleys.
                if(age>=-22 && age<12)blade(z,i,age);
            }else if(cast.spell()==Spell.MIRRORS)mirror(z,i,age);
            else if(age>=-25)dash(z,i,age);
        }
    }

    /** Small, bounded sprays. The floating ice and swords are always visible on Minimal. */
    static void particles(ClientLevel world,SnowGoddess g,DivineCast cast,int clock,int detail,DustParticleOptions dust){
        var rng=world.random;
        int remain=(cast.spell()==Spell.BLIZZARD?98:55)>>detail;
        if(cast.spell()==Spell.AEGIS){
            int age=clock-cast.windup();
            int count=(age==0?52:g.shieldFlash()>=6?26:age<0?6:0)>>detail;
            for(int j=0;j<count;j++){
                double u=rng.nextDouble()*2-1;
                Vec3 direction=polar(rng.nextDouble()*TAU,sqrt(1-u*u)).add(0,u,0);
                Vec3 p=g.position().add(0,1,0).add(direction.scale(1.48));
                double s=age>=0?.19:g.shieldFlash()>4?.1:.008;
                world.addParticle(j%4==0?ParticleTypes.ELECTRIC_SPARK:dust,true,p.x,p.y,p.z,
                    direction.x*s,direction.y*s+.03,direction.z*s);
            }
            return;
        }
        boolean rain=cast.spell()==Spell.BLIZZARD;
        if(rain && !cast.zones().isEmpty() && clock<cast.duration()-21){
            Vec3 center=cast.zones().get(0).from();
            for(int i=0;i<(11>>detail);i++){
                double a=rng.nextDouble()*TAU;
                Vec3 at=center.add(polar(a,5+rng.nextDouble()*11)).add(0,rng.nextDouble()*6,0);
                Vec3 vel=polar(a+2,.23).add(0,.37+rng.nextDouble()*.41,0);
                world.addParticle(i%3==0?ParticleTypes.END_ROD:ParticleTypes.SNOWFLAKE,true,at.x,at.y,at.z,vel.x,vel.y,vel.z);
            }
        }
        for(var z:cast.zones()){
            int age=clock-cast.windup()-z.delay();
            if(age>(rain?6:10) || age<-(rain?22:0))continue;
            int count=rain?(age<0?2:age<2?8:3):(age<0?4:age<3?24:8);
            count=min(remain,max(1,count>>detail));remain-=count;
            for(int i=0;i<count;i++){
                double a=rng.nextDouble()*TAU,f=rng.nextDouble();
                Vec3 at,vel;
                if(rain){
                    if(age<0){
                        double height=altitude(z,age);
                        at=z.from().add(polar(a,.46)).add(0,height+f*4,0);
                        vel=polar(a+PI*.5,.11).add(0,age< -10?-.03:.39,0);
                    }else{
                        at=z.from().add(polar(a,z.radius()*f)).add(0,.17,0);
                        vel=polar(a,.3).add(0,.12+rng.nextDouble()*.44,0);
                    }
                }else{
                    at=z.to().add(polar(a,rng.nextDouble())).add(0,.32,0);
                    vel=polar(a,.18).add(0,rng.nextDouble()*.45,0);
                }
                world.addParticle(i%4==0?ParticleTypes.SNOWFLAKE:i%5==2?ParticleTypes.END_ROD:dust,true,
                    at.x,at.y,at.z,vel.x,vel.y,vel.z);
            }
            if(remain==0)break;
        }
    }

    // Low-overdraw strokes for the hundreds of motes in a blizzard.
    private void silk(Vec3 p,Vec3 q,double width,int color,double alpha){
        if(alpha<=.008)return;
        Vec3 h=m.eye().subtract(p).cross(q.subtract(p)).normalize().scale(width);
        m.quad(p.add(h),q.add(h),q.subtract(h),p.subtract(h),color,alpha,alpha);
    }
    private void twinkle(Vec3 point,double radius,int tint,double alpha){
        Vec3 right=m.eye().subtract(point).cross(UP).normalize().scale(radius);
        Vec3 top=point.add(0,radius*1.6,0),bottom=point.add(0,-radius*1.6,0);
        m.quad(top,point.add(right.scale(.36)),bottom,point.subtract(right.scale(.36)),tint,alpha,.82*alpha);
        m.quad(point.add(right),point.add(0,radius*.25,0),point.subtract(right),point.add(0,-radius*.25,0),WHITE,.96*alpha,alpha);
    }
    private void hoop(Vec3 o,double r,double width,int color,double alpha,int n){
        Vec3 p=o.add(r,0,0);
        for(int i=1;i<=n;i++){
            Vec3 q=o.add(polar(TAU*i/n,r));
            silk(p,q,width,color,alpha);p=q;
        }
    }
    private void flake(Vec3 o,double angle,double r,double width,int color,double alpha,boolean fork){
        for(int k=0;k<6;k++){
            double a=angle+TAU*k/6;
            Vec3 tip=o.add(polar(a,r));
            silk(o,tip,width,color,alpha);
            if(fork){
                Vec3 joint=o.add(polar(a,r*.55));
                silk(joint,joint.add(polar(a-.86,.37*r)),width*.8,color,alpha);
                silk(joint,joint.add(polar(a+.86,.37*r)),width*.8,color,alpha);
            }
        }
    }
    private void gather(Vec3 center,double duration){
        double close=ease(0,24,t),fade=ease(duration-10,duration-27,t);
        if(fade<=0)return;
        Vec3 crown=center.add(0,14.9+.44*cos(.12*t),0);
        double charge=ease(0,11,t)*fade;
        // Flakes spiral off the ground, collect under a snowflake seal, and condense above each target.
        int n=detail==0?228:detail==1?132:54;
        for(int i=0;i<n;i++){
            double f=(t*.026+i*.6180339)%1;
            double a=i*2.399963+4*f;
            double r=(9+(i%9)*1.26)*(1-.85*f*f);
            double y=.32+f*(14+.12*(i%12));
            Vec3 particle=center.add(polar(a,r)).add(0,y,0);
            double alpha=sin(f*PI)*charge;
            if(i%11==0 && detail==0)twinkle(particle,.13+.024*(i%6),WHITE,alpha);
            else{
                Vec3 tail=particle.add(polar(a-PI*.43,.22+.04*(i%7))).add(0,-.15-(i%6)*.05,0);
                silk(particle,tail,.025+.013*(i%4),i%5==0?ICE:WHITE,alpha);
            }
        }
        double rot=t*.028,rad=close*(7.2+.3*cos(.158*t));
        if(rad>.1){
            hoop(crown,rad,.086,ICE,charge*.85,42);
            hoop(crown,rad+.44,.046,WHITE,charge*.7,42);
            flake(crown,rot,rad,.099,WHITE,.76*charge,true);
            for(int i=0;i<12;i++){
                Vec3 tip=crown.add(polar(rot+TAU*i/12,rad+.71));
                twinkle(tip,.23,i%2==0?GOLD:WHITE,.91*charge);
            }
        }
    }

    private void blade(Zone z,int index,double age){
        Vec3 at=z.from().add(0,.12,0);
        double fade=ease(-22,-19,age)*ease(12,4,age);
        double facing=.14*t+index*.38;
        double r=z.radius();
        if(age>=0){
            double spurt=sin(unit(age/10)*PI);
            for(int i=0;i<(detail==2?3:6);i++){
                double a=TAU*i/6+index;
                Vec3 foot=at.add(polar(a,.43));
                Vec3 spark=at.add(polar(a,.61+r*ease(0,11,age)*.9)).add(0,spurt*(1+i%3*.86),0);
                silk(foot,spark,.068,ICE,fade);
                twinkle(spark,.14,WHITE,fade);
            }
        }
        double h=altitude(z,age);
        Vec3 tip=at.add(0,h,0);
        double form=ease(-22,-13,age)*ease(12,5,age);
        if(form<.02)return;
        double size=form*(index%9==0?1.16:.92);
        // A faceted, double-edged blade. Its broad face turns slowly, without ever going edge-on.
        Vec3 right=m.eye().subtract(tip).cross(UP).normalize();
        if(right.lengthSqr()<.01)right=polar(index,1);
        Vec3 across=right.yRot((float)(sin(facing)*.55)).scale(size);
        Vec3 front=UP.cross(across);
        Vec3 root=tip.add(0,3.55*size,0);
        Vec3 ridge=root.add(front.scale(.18)),bevel=tip.add(0,.81*size,0);
        for(int sign=-1;sign<=1;sign+=2){
            Vec3 high=root.add(across.scale(sign*.34)),low=bevel.add(across.scale(sign*.205));
            m.quad(ridge,high,low,tip,sign==1?ICE:LAPIS,.97*fade,.95*fade);
            silk(tip,low,.044,WHITE,fade);
            silk(low,high,.041,WHITE,fade);
            Vec3 guard=root.add(across.scale(sign*.93)).add(0,-.47*size,0);
            Vec3 corner=root.add(across.scale(sign*.6)).add(0,.24*size,0);
            m.quad(root.add(0,.13*size,0),corner,guard,high,GOLD,.96*fade,fade);
            silk(corner,guard,.06,WHITE,fade);
        }
        Vec3 end=root.add(0,.93*size,0);
        m.beam(tip,ridge,.057,WHITE,fade);
        silk(root,end,.097,INDIGO,fade);
        silk(root,end,.039,GOLD,fade);
        twinkle(ridge,.235*size,GOLD,fade);
        twinkle(end,.18*size,WHITE,fade);
    }

    private void mirror(Zone z,int index,double age){
        double alpha=ease(index*3,index*3+8,t)*ease(15,4,age);
        if(alpha<=0)return;

        Vec3 d=z.to().subtract(z.from()).normalize(),side=d.cross(UP);
        Vec3 anchor=z.from().add(0,1.43,0);
        Vec3 disc=anchor.subtract(d.scale(.67));
        // The portal stays behind each model. Only its edges are bright.
        Vec3 last=null;
        for(int i=0;i<=24;i++){
            double a=i*TAU/24;
            Vec3 point=disc.add(side.scale(cos(a)*1.01)).add(0,sin(a)*1.35,0);
            if(last!=null){
                m.quad(last,point,disc,disc,i%2==0?INDIGO:VIOLET,.32*alpha,.025*alpha);
                m.beam(last,point,.028,i%3==0?WHITE:VIOLET,alpha);
            }
            if(i%4==0)twinkle(point,.113,ROSE,alpha);
            last=point;
        }
        if(age<0)return;
        Vec3 end=z.to().add(0,1.34,0);
        Vec3 middle=anchor.lerp(end,ease(0,6,age));
        Vec3 prev=middle.add(side.scale(-z.radius()));
        for(int i=1;i<=18;i++){
            double a=i*PI/18;
            Vec3 p=middle.add(side.scale(-z.radius()*cos(a))).add(d.scale(.94*sin(a))).add(0,.52*sin(2*a),0);
            m.beam(prev,p,.067,WHITE,alpha);
            m.quad(prev,p,p.subtract(d.scale(.98)),prev.subtract(d.scale(.98)),VIOLET,.83*alpha,0);
            prev=p;
        }
    }
    private void dash(Zone z,int index,double age){

        if(age<=-6)return;

        Vec3 step=z.to().subtract(z.from()),side=step.normalize().cross(UP);
        double travel=ease(-6,0,age);
        Vec3 start=z.from().add(0,1.18,0),tip=start.add(step.scale(travel));
        double flash=ease(-6,-3,age)*ease(9,0,age);
        Vec3 previous=null;
        for(int i=0;i<=20;i++){
            double a=(i/20.-.5)*PI*1.23;
            Vec3 p=tip.add(side.scale(sin(a)*z.radius())).add(step.normalize().scale(cos(a)*1.49))
                .add(0,(index%2==0?.74:-.74)*sin(a),0);
            if(previous!=null){
                m.beam(previous,p,.069,WHITE,flash);
                m.quad(previous,p,p.lerp(tip,.41),previous.lerp(tip,.41),GOLD,.76*flash,0);
            }
            previous=p;
        }
    }

    private void aegis(Vec3 center,double age,double flash){
        double vanish=ease(17,4,age),shatter=ease(0,17,age);
        double r=(1.36+.11*sin(t*.18)+.15*flash)*(.86+.14*ease(0,5,t));
        Vec3 view=m.eye().subtract(center).normalize();
        int count=10;
        double spin=t*.041;
        // Staggered polygon belts enclose the entire body, capped at each pole.
        Vec3[][] vertices=new Vec3[5][count];
        for(int row=0;row<=4;row++){
            double angle=(row-2)*PI/4;
            for(int k=0;k<count;k++){
                double a=spin+TAU*(k+(row%2)*.5)/count;
                vertices[row][k]=polar(a,r*cos(angle)).add(0,r*1.16*sin(angle),0);
            }
        }
        for(int row=0;row<4;row++)for(int k=0;k<count;k++){
            int next=(k+1)%count;
            Vec3 a=vertices[row][k],b=vertices[row][next],c=vertices[row+1][k],d=vertices[row+1][next];
            Vec3 lower=row%2==0?c:d,upper=row%2==0?b:a;
            if(row>0)facet(center,view,a,b,lower,k*2+row*20,flash,shatter,vanish);
            if(row<3)facet(center,view,c,d,upper,k*2+row*20+1,flash,shatter,vanish);
        }
        for(int k=-1;k<=1;k+=2){
            double tilt=.31*k;
            Vec3 prev=null;
            for(int i=0;i<=48;i++){
                double a=TAU*i/48;
                Vec3 at=center.add(polar(a,r*1.13+shatter*.67)).add(0,k*.33+tilt*sin(a+t*.09),0);
                if(prev!=null)silk(prev,at,.021,k>0?MINT:GOLD,.85*vanish);
                if(i%8==0)twinkle(at,.063+flash*.067,WHITE,vanish);
                prev=at;
            }
        }
        if(flash>0){
            double scale=1+(1-flash)*.78;
            hoop(center,r*scale,.094,WHITE,flash,36);
            hoop(center.add(0,.14,0),r*scale+.13,.038,MINT,flash,36);
        }
    }
    private void facet(Vec3 center,Vec3 view,Vec3 a,Vec3 b,Vec3 c,int seed,double flash,double split,double opacity){
        Vec3 normal=a.add(b).add(c).normalize();
        double dot=normal.dot(view),rim=pow(1-abs(dot),2);
        double spec=pow(.5+.5*cos(dot*5+t*.18+seed*.62),7);
        // As the shield expires the faces detach individually and drift outward.
        Vec3 shift=center.add(normal.scale(split*(.75+.31*(seed%5)))).add(0,-split*split*1.38,0);
        Vec3 ctr=a.add(b).add(c).scale(1./3);
        a=shift.add(a.lerp(ctr,split*.9));
        b=shift.add(b.lerp(ctr,split*.9));
        c=shift.add(c.lerp(ctr,split*.9));
        double visibility=(dot<0?.45:1)*opacity;
        double alpha=(.055+.31*rim+.17*spec+.27*flash)*visibility;
        int tint=flash>.65?WHITE:seed%3==0?ICE:seed%3==1?LAPIS:MINT;
        m.quad(a,b,c,c,tint,alpha*1.18,alpha*.71);
        double line=(.16+.43*rim+.15*spec+.31*flash)*visibility;
        silk(a,b,.012+flash*.012,WHITE,line);
        silk(b,c,.013+flash*.016,ICE,line);
        silk(c,a,.013+flash*.012,MINT,line);
        if(seed%5==0 || flash>.28)twinkle(c,.03+.081*flash,WHITE,visibility);
    }
}

