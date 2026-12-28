package io.github.n1ming.iceworld.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.n1ming.iceworld.boss.*;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Procedural, world-space geometry. All effects share one emissive atlas draw. */
final class Ceremony {
    private static final double TAU = 2*Math.PI;
    private static final int AQUA=0x62fffc, BLUE=0x4278ff, WHITE=0xf7ffff, GOLD=0xffcd64, ORANGE=0xff732b,
            MINT=0x68ffd2, VIOLET=0xbd83ff;
    private final PoseStack.Pose world;
    private final VertexConsumer out;
    private final float fade;
    private final double t;
    private final boolean death;
    private double facingX=1,facingZ;

    static float ease(double start,double end,double value) {
        float x=(float)Mth.clamp((value-start)/(end-start),0,1);
        return x*x*(3-2*x);
    }

    // Shared by the feet, the celestial ornamentation and the camera target.
    static float lift(int scene,double t){
        return switch(scene){
            case 1 -> 6f*(1-ease(.06,.77,t));
            case 2 -> 3.3f*ease(.03,.47,t)*ease(.88,.62,t);
            case 3 -> 3f*ease(.21,.60,t);
            default -> 0;
        };
    }

    Ceremony(PoseStack stack, VertexConsumer vc, IceBoss boss, float partial) {
        world=stack.last();
        out=vc;
        death=boss.isDeadOrDying();
        boolean change=boss instanceof SnowGoddess g && g.transforming();
        boolean radiant=boss instanceof SnowGoddess g && g.divine() && !death && !boss.inArrival();
        t=change?((SnowGoddess)boss).transitionProgress()+partial/SnowGoddess.TRANSITION_TICKS:Mth.clamp(death ? (boss.departureTicks()+partial)/boss.departureDuration()
                : (boss.arrivalTicks()+partial)/boss.arrivalDuration(),0,1);
        fade=radiant?1:ease(0,.08,t)*ease(1,.90,t);
        if(boss instanceof SnowGoddess q){
            Vec3 v=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
                    .subtract(q.getPosition(partial));
            double d=v.horizontalDistance();
            if(d>.05){facingX=v.z/d;facingZ=v.x/d;}
            if(radiant){diadem(boss.tickCount+partial,q.eclipse());return;}
        }
        if(change){apotheosis((SnowGoddess)boss);return;}
        if (boss instanceof FrostTroll) {
            if(death) avalanche(); else earthquake();
        } else if (boss instanceof IceEmperor) {
            if(death) finalEdict(); else armada();
        } else if(death) {requiem();}
        else {portal();aurora();}
    }

    private static Vec3 point(double a,double radius,double y) {
        return new Vec3(Math.cos(a)*radius,y,Math.sin(a)*radius);
    }

    private void vertex(Vec3 p,int color,double alpha) {
        int opacity=Mth.clamp((int)Math.round(255*fade*alpha),0,255);
        // White center texel of the star tile in regalia.png.
        out.vertex(world.pose(),(float)(p.x*facingX+p.z*facingZ),(float)p.y,(float)(p.z*facingX-p.x*facingZ))
                .color(color>>16&255,color>>8&255,color&255,opacity)
                .uv(24.5f/128,24.5f/64).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(world.normal(),0,1,0).endVertex();
    }
    private void quad(Vec3 a,Vec3 b,Vec3 c,Vec3 d,int start,int end,double alpha,double beta) {
        vertex(a,start,alpha);vertex(b,start,alpha);vertex(c,end,beta);vertex(d,end,beta);
    }
    private void stroke(Vec3 a,Vec3 b,double width,int color,double alpha) {
        Vec3 axis=b.subtract(a).normalize();
        Vec3 v=axis.cross(Math.abs(axis.y)>.96 ? new Vec3(0,0,1) : new Vec3(0,1,0)).normalize().scale(width);
        Vec3 w=v.cross(axis);
        quad(a.add(v),a.subtract(v),b.subtract(v),b.add(v),color,color,alpha,alpha);
        quad(a.add(w),a.subtract(w),b.subtract(w),b.add(w),color,color,alpha,alpha);
    }

    private void rim(double radius,double y,double width,double offset,int count,int skip,int tint,double alpha) {
        for (int i=0;i<count;i++) {
            if(skip>0 && i%skip==0) continue;
            double a=offset+i*TAU/count,b=a+TAU/count;
            quad(point(a,radius-width,y),point(b,radius-width,y),point(b,radius+width,y),point(a,radius+width,y),
                    tint,tint,alpha,alpha);
        }
    }

    // Bipyramid with a bright facet facing the player, split at the girdle.
    private void gem(Vec3 foot,Vec3 top,double radius,double cut,int base,int tip,double alpha,double spin) {
        Vec3 center=foot.lerp(top,cut);
        Vec3 dir=top.subtract(foot).normalize();
        Vec3 x=dir.cross(Math.abs(dir.z)>.96?new Vec3(0,1,0):new Vec3(0,0,1)).normalize().scale(radius);
        Vec3 z=dir.cross(x);
        Vec3 prev=center.add(x.scale(Math.cos(spin))).add(z.scale(Math.sin(spin)));
        for(int i=1;i<=5;i++) {
            double a=spin+TAU*i/5;
            Vec3 next=center.add(x.scale(Math.cos(a))).add(z.scale(Math.sin(a)));
            double lum=alpha*(i%2==0 ? .52 : .95);
            quad(prev,next,top,top,base,tip,lum,alpha);
            quad(next,prev,foot,foot,base,tip,lum,alpha*.6);
            prev=next;
        }
    }

    private void earthquake() {
        double fire=ease(.46,.65,t),wave=ease(.51,1,t);

        rim(6+14*wave,.24,.3,0,88,0,WHITE,fire*(1-wave));
        for(int i=0;i<14;i++) {
            double a=i*TAU/14+.19, size=.6+.42*Math.cos(i*2.23);
            double rise=ease(i%3*.05,.32+i%3*.05,t);
            double shatter=ease(.38+.024*(i%5),.96,t);
            double r=12+.95*Math.sin(i*4.25);
            // The glacier prison bursts into outward-flying tusks when the troll slams down.
            double h=21*rise*(1-.76*shatter)*(.51+.49*size);
            double y=shatter*(1-shatter)*16;
            Vec3 foot=point(a,r+3*shatter,y);
            Vec3 top=point(a,r-2+6*shatter,h+y);
            gem(foot,top,(1+size)*rise*(1-shatter*.59),.24,BLUE,AQUA,.83-.39*shatter,a);
            Vec3 start=point(a,2,.21);
            for (int j=0;j<6;j++) {
                double angle=a+(j%2==0?.055:-.045);
                Vec3 next=point(angle,3+j*3.1,.21);
                stroke(start,next,.08+.11*fire,ORANGE,.88);
                if (j%2==0) stroke(next,point(angle+.2,4.8+j*3,.2),.062,GOLD,.92);
                start=next;
            }
        }
        for(int i=0;i<49;i++) {
            double a=i*2.39, f=ease(.38+i%7*.036,.98,t);
            double y=f*(1-f)*(24+2*(i%9))+.3;
            double r=3+18*f;
            if(f<=0 || f>=1) continue;
            gem(point(a,r,y),point(a,r+.7,y+1+i%4*.55),.25+.12*(i%4),.42,ORANGE,WHITE,.9,a+t*7);
        }
    }

    private void armada() {
        double shift=ease(.16,.78,t),collapse=ease(.59,.96,t);
        double spin=t*2.3+shift*2.8;
        // Crimson standards fan out behind the charge, then catch the sweep of his sword.
        for(int sign:new int[]{-1,1}) for(int k=0;k<3;k++) {
            double x=sign*(1.49+k*1.15),z=-2.9+k*.67;
            double h=(5.6-k*.71)*ease(k*.06,.27+k*.06,t)*ease(.94,.69,t);
            Vec3 top=new Vec3(x,h,z);
            stroke(new Vec3(x,.14,z),top,.032,GOLD,1);
            stroke(top.add(-.49,0,0),top.add(.49,0,0),.04,GOLD,1);
            Vec3 last=top;
            for(int i=1;i<14;i++) {
                Vec3 next=new Vec3(x,h*(1-i*.049),z+Math.sin(i*.48+t*13)*i*.025);
                quad(last.add(-.4,0,0),last.add(.4,0,0),next.add(.4,0,0),next.add(-.4,0,0),0xe32936,0xbf142c,.81,.81);
                stroke(last.add(.33,0,.012),next.add(.33,0,.012),.021,GOLD,.95);
                last=next;
            }
            gem(top.add(0,-h*.21,.15),top.add(0,-h*.4,.15),.18,.6,GOLD,WHITE,.87,0);
        }
        double slash=ease(.29,.56,t);
        for(int i=0;i<42;i++) {
            double a=slash*4.5-2.08-i*.051;
            Vec3 l=point(a,3.25,1.6+.5*Math.cos(a));
            Vec3 b=point(a+.051,3.25,1.6+.5*Math.cos(a+.051));
            double f=ease(.25,.36,t)*ease(.72,.51,t)*(1-i/42.);
            stroke(l,b,.084*f,WHITE,f);
            quad(l,b,b.scale(.69),l.scale(.69),GOLD,ORANGE,f,0);
        }
        // Eight spectral blades point down on entry.
        for(int i=0;i<8;i++) {
            double a=TAU*i/8+spin;
            double strike=ease(.28+(i%4)*.06,.55+(i%4)*.06,t);
            double h=.19+(1-strike)*(3.9+.7*Math.sin(i*1.2));
            double r=3.55+.62*(1-strike);
            double s=1-collapse*.87;
            Vec3 tip=point(a,r,h),grip=tip.add(0,1.94*s,0);
            gem(tip,grip,.18*s,.86,BLUE,AQUA,.95,a+t*5);
            stroke(tip,grip,.037*s,WHITE,.98);
            Vec3 wing=point(a+1.57,.48*s,0);
            stroke(grip.add(wing),grip.subtract(wing),.062*s,GOLD,1);
            stroke(grip,grip.add(0,.59*s,0),.056*s,ORANGE,1);
            gem(grip.add(0,-.13*s,0),grip.add(0,.18*s,0),.16*s,.5,GOLD,WHITE,1,a);
            {
                Vec3 base=point(a,r,.16), d=wing.scale(.35);
                quad(base.add(d),base.subtract(d),grip.subtract(d),grip.add(d),AQUA,BLUE,.23,0);
            }
        }
        double crownY=2.54+3.6*(1-shift);
        double r=.94+collapse*2.4;
        rim(r,crownY,.045,spin,40,0,GOLD,.98);
        for (int i=0;i<10;i++) {
            double a=-spin+i*TAU/10;
            Vec3 top=point(a,r*1.13,crownY+(i%2==0?.93:.42));
            Vec3 l=point(a-TAU/20,r,crownY),b=point(a+TAU/20,r,crownY);
            quad(l,b,top,top,GOLD,WHITE,.28,.86);
            stroke(l,top,.031,GOLD,1);stroke(b,top,.031,GOLD,1);
            gem(top.add(0,-.09,0),top.add(0,.11,0),.092,.5,AQUA,WHITE,1,a);
        }
    }

    private void aurora() {
        double scale=.28,radius=3.3;
        // A lunar arch, viewed face-on, framing the goddess as she descends.
        for(int i=0;i<80;i++) {
            double a=(i/80.-.5)*4.96,b=a+4.96/80;
            double y=lift(1,t)+1.15;
            double r=(1.9+1.2*ease(.7,.46,t))*ease(0,.27,t);
            Vec3 left=new Vec3(-r*Math.cos(a),y+r*Math.sin(a),-2);
            Vec3 right=new Vec3(-r*Math.cos(b),y+r*Math.sin(b),-2);
            double w=.21*(1+Math.cos(a*1.26));
            quad(left,right,right.add(w,0,0),left.add(w,0,0),WHITE,VIOLET,.91,.49);
            stroke(left,right,.014,WHITE,.96);
        }
        // Three helices with a translucent aurora curtain and a luminous leading edge.
        for (int band=0;band<3;band++) {
            int tint=band==0 ? MINT : band==1 ? VIOLET : AQUA;
            for(int i=0;i<42;i++) {
                double q=i/42., d=1/42., a=t*5+TAU*(band/3.+q*.81);
                double h=7.9;
                double r=radius*(.42+.61*Math.sin(q*Math.PI));
                Vec3 l=point(a,r,.4+h*q),b=point(a+TAU*.81*d,radius*(.42+.61*Math.sin((q+d)*Math.PI)),.4+h*(q+d));
                double edge=Math.sin(q*Math.PI);
                double tail=1.35*(1+.45*Math.sin(a*8+t*20));
                quad(l,b,b.add(0,tail,0),l.add(0,tail,0),tint,BLUE,.26*edge,0);
                stroke(l,b,.042*scale,tint,.8*edge);
            }
        }
        for(int i=0;i<24;i++) {
            double a=TAU*i/24-t*2.57;
            double h=lift(1,t)+.51;
            double r=radius*(.81+.32*ease(.4,1,t));
            h+=Math.sin(a*3)*scale*.54;
            gem(point(a,r,h-scale*.48),point(a,r,h+scale*.48),scale*.2,.5,i%2==0 ? AQUA : VIOLET,WHITE,.9,a);
        }
    }

    private void avalanche() {
        double hit=ease(.51,.61,t);
        // A chain snaps as the giant falls; ice and basalt skid along the floor.
        for(int side:new int[]{-1,1})for(int i=0;i<15;i++){
            double gap=ease(.18+i*.014,.79,t);
            double x=side*(.55+i*1.12+gap*5);
            double y=(19-i*.8)*(1-gap)+gap*(1-gap)*(i%4+2)*4+.51;
            Vec3 mid=new Vec3(x,y,4.8-i*.49);
            Vec3 top=mid.add(0,i%2==0?.58:.14,.12);
            Vec3 bottom=mid.scale(2).subtract(top);
            for(int j:new int[]{-1,1}) {
                Vec3 end=mid.add(.8*j,-.07,i%2==0?.05:.46*j);
                stroke(top,end,.112,0xcca373,1);
                stroke(bottom,end,.112,0xb06f44,1);
            }
        }
        if(hit<=0)return;
        for(int i=0;i<84;i++) {
            double a=i*2.399, f=ease(.5+.013*(i%11),.91+.01*(i%9),t);
            double r=3+(8+i%11)*f;
            double h=.22+(i%7+2)*4*f*(1-f);
            Vec3 center=point(a,r,h);
            gem(center,center.add(1.9*Math.cos(a),.7+i%4,1.9*Math.sin(a)),.49+(i%4)*.3,.49,0x334270,0xa7efff,hit,a+t*9);
            stroke(point(a,r*.57,.18),point(a,r,.18),.14,WHITE,hit*(1-f));
        }
    }

    private void finalEdict() {
        // The crown falls to the floor; each golden cut destroys one horizontal band.
        double drop=ease(.09,.55,t);
        double y=3.02-2.91*drop+.44*Math.abs(Math.sin(19*(t-.55)))*ease(.87,.55,t)*(t>.55?1:0);
        rim(.76,y,.04,0,48,0,GOLD,1);
        for(int i=0;i<8;i++){
            double a=TAU*i/8;
            Vec3 tip=point(a,.86,y+.49);
            stroke(point(a-.3927,.76,y),tip,.037,GOLD,1);
            stroke(point(a+.3927,.76,y),tip,.037,GOLD,1);
            gem(tip.add(0,-.1,0),tip.add(0,.09,0),.077,.5,ORANGE,WHITE,1,a);
        }
        for(int i=0;i<9;i++) {
            double cut=ease(.31+i*.045,.53+i*.045,t);
            if(cut<=0 || cut>=1)continue;
            int sign=(i%2==0?1:-1);
            Vec3 start=new Vec3(6*sign*(cut-1),.21+i*.31,.68);
            Vec3 end=start.add(6*sign,.13,0);
            stroke(start,end,.032,WHITE,1);
            for(int k=0;k<8;k++){
                Vec3 pt=end.add(-sign*.19*k,cut*Math.sin(k*3.9)*.6,.13*k);
                stroke(pt,pt.add(-sign*.26,0,0),.023,k%2==0?ORANGE:GOLD,1);
            }
            quad(start,end,end.add(0,.2,0),start.add(0,.2,0),ORANGE,GOLD,.92,0);
        }
    }

    // Six double-edged petals open behind the figure like a snow crystal.
    private void rosette(double height,double r,double spin,double opacity,boolean dark){
        if(opacity<=.01 || r<.01)return;
        int edge=dark?0xff98dc:0xffdf88;
        int core=dark?0x882391:BLUE;
        for(int i=0;i<6;i++){
            double a=spin+i*TAU/6;
            Vec3 center=new Vec3(0,height,-.82*r);
            Vec3 axis=new Vec3(Math.cos(a),Math.sin(a),0);
            Vec3 cross=new Vec3(-axis.y,axis.x,0);
            Vec3 foot=center.add(axis.scale(.36*r)), head=center.add(axis.scale(1.04*r));
            for(int sign:new int[]{-1,1}){
                Vec3 joint=center.add(axis.scale(.66*r)).add(cross.scale(.135*r*sign));
                Vec3 tip=joint.add(axis.scale(.065*r)).add(cross.scale(sign*.133*r));
                quad(foot,joint,head,head,core,WHITE,.06*opacity,.43*opacity);
                stroke(foot,joint,r*.005,edge,.79*opacity);
                stroke(joint,head,r*.006,WHITE,.91*opacity);
                stroke(joint,tip,r*.005,edge,.84*opacity);
                gem(tip.add(0,-r*.035,0),tip.add(0,r*.035,0),.019*r,.45,core,WHITE,opacity,a);
            }
        }
    }

    // An egg of interlocked ice facets around the folded wings. The shell cracks on
    // beat 127 and every fragment follows a separate arc, leaving the arena unobstructed.
    private void apotheosis(SnowGoddess queen) {
        double h=queen.getBbHeight();
        double center=lift(2,t)+h*.51;
        double radius=1.04+.33*ease(.11,.55,t);
        rosette(center,1.9+1.75*ease(.51,.8,t),t*2.2,ease(.16,.57,t)*ease(.98,.8,t),false);
        double cage=ease(.03,.32,t)*ease(.8,.57,t);
        for(int i=0;i<18;i++){
            double angle=i*TAU/18+t*1.7;
            int col=i%3==0?VIOLET:BLUE;
            double burst=ease(.565+i%3*.014,.87,t);
            for(int j=0;j<6;j++){
                double a=angle+.075*j;
                double lo=j/6.*Math.PI,hi=(j+1)/6.*Math.PI;
                double offset=burst*(3.3+i%4*.84);
                double dy=burst*(j-2)*.95+burst*(1-burst)*6;
                double bottom=center+dy-radius*Math.cos(lo)*1.21;
                double top=center+dy-radius*Math.cos(hi)*1.21;
                double x=radius*Math.sin(lo)+offset,z=radius*Math.sin(hi)+offset;
                Vec3 l=point(a,x,bottom),r=point(a+.32,x,bottom),m=point(a+.39,z,top),n=point(a+.07,z,top);
                quad(l,r,m,n,col,j%2==0?AQUA:MINT,.11*cage,.23*cage);
                stroke(l,m,.006+radius*.0018,j%2==0?WHITE:AQUA,.87*cage);
                stroke(l,n,.006,VIOLET,.87*cage);
                if(burst>0)gem(l,l.add(0,.44,0),.075,.47,VIOLET,WHITE,cage,a);
            }
        }
        // Fountains sweep up the outside of the shell. Sparkle density is independent of FPS.
        for(int i=0;i<208;i++) {
            double f=(i*.618+t*1.86)%1;
            double a=i*2.4+f*4.4;
            double r=radius*(.94+.38*Math.sin(f*Math.PI))+(i%7)*.094;
            Vec3 p=point(a,r,Math.max(0,center-radius)+2*radius*f);
            stroke(p,p.add(.047*Math.sin(a),-.073-i%6*.032,-.047*Math.cos(a)),.006+i%4*.003,
                    i%2==0?WHITE:MINT,Math.sin(f*Math.PI));
        }
        double spread=ease(.56,.8,t);
        if(spread>0) {
            for(int k=0;k<3;k++)rim(1+(14-k*1.6)*spread,.16+k*.22,.06,0,92,0,k==0?WHITE:VIOLET,1-spread);
        }
        coronation(center+1.14+1.73*ease(.85,.61,t),.48+.73*ease(.85,.61,t),t*2,
                ease(.47,.68,t)*ease(.97,.86,t));
        if(t>.81)nova(t,.825,18,.46,GOLD);
    }

    private void coronation(double y,double radius,double spin,double a){
        if(a<=0)return;
        rim(radius,y,radius*.027,spin,96,0,GOLD,a);
        rim(radius*.88,y+radius*.084,radius*.016,spin,96,4,AQUA,a);
        for(int j=0;j<12;j++){
            double angle=spin+j*TAU/12;
            Vec3 apex=point(angle,radius*1.12,y+radius*(j%2==0?.85:.46));
            Vec3 l=point(angle-TAU/24,radius,y),r=point(angle+TAU/24,radius,y);
            quad(l,r,apex,apex,GOLD,WHITE,a*.12,a*.64);
            stroke(l,apex,.013*radius,GOLD,a);stroke(apex,r,.013*radius,GOLD,a);
            gem(apex.add(0,-.12*radius,0),apex.add(0,.11*radius,0),.049*radius,.52,BLUE,WHITE,a,angle);
        }
    }
    private void nova(double frame,double begin,double r,double height,int color) {
        double f=ease(begin,begin+.155,frame);
        if(f<=0||f>=1)return;
        double k=Math.min(1,r/52);
        rim(r*f,height,k*(.14+.54*(1-f)),0,132,0,color,1-f);
        for(int i=0;i<54;i++){
            double angle=i*TAU/54+f*.24;
            Vec3 tail=point(angle-.051,r*f*.76,height+.5*k);
            Vec3 head=point(angle,r*f,height+(.5+(i%5)*2*f)*k);
            stroke(tail,head,.17*k,color,1-f);
            gem(head,head.add(0,k*(.6+i%7),0),.46*k,.51,color,WHITE,1-f,angle);
        }
    }
    private void portal() {
        double open=ease(0,.36,t)*ease(.95,.66,t);
        double height=lift(1,t)+1.12;
        double rx=3.2*open,ry=3.8*open;
        for(int j=0;j<104;j++){
            double a=j*TAU/104+t,b=a+TAU/104;
            Vec3 l=new Vec3(Math.sin(a)*rx,height+ry*Math.cos(a),-2.3);
            Vec3 r=new Vec3(Math.sin(b)*rx,height+ry*Math.cos(b),-2.3);
            Vec3 c=new Vec3(0,height,-2.42);
            quad(l,r,c,c,j%2==0?BLUE:VIOLET,0x170d44,.57*open,.83*open);
            stroke(l,r,.024,WHITE,open);
            if(j%4==0){
                Vec3 point=new Vec3(Math.sin(a)*(rx+.49),height+(ry+2.1)*Math.cos(a),-6);
                gem(l,point,.112,.38,VIOLET,WHITE,open,t*5);
            }
        }
        for(int j=0;j<164;j++){
            double f=(j*.618+t*1.97)%1, a=j*2.396;
            Vec3 p=point(a,1.5+6.4*ease(1,0,f),.07+f*8.4);
            stroke(p,p.add(0,.36*(j%3+1),0),.011+j%4*.006,j%2==0?WHITE:VIOLET,Math.sin(f*Math.PI)*.78);
        }
        rosette(height,2.8,-t*1.64,open,false);
        nova(t,.7,13,.12,AQUA);
    }
    private void requiem() {
        double k=.115;
        double center=lift(3,t)+1.09;
        double explode=ease(.681,.896,t);
        double inward=ease(.34,.663,t);
        rosette(center,2.56+12*explode,t*3.14,ease(.03,.23,t)*ease(.56,.36,t),true);
        rosette(center,1.21+14*explode,-t*2.27,ease(.58,.68,t)*ease(.96,.8,t),false);
        // The heavens crack in six directions before being sucked into the core.
        Vec3 core=new Vec3(0,center,0);
        double reach=k*(1-inward)*ease(0,.26,t);
        if(reach>0){
            for(int i=0;i<12;i++){
                Vec3 last=core;
                for(int j=1;j<9;j++){
                    double a=i*TAU/12+.13*Math.sin(i+j*4.19);
                    Vec3 knot=point(a,j*5.7*reach,center+j*(i%3-1)*3.6*reach);
                    stroke(last,knot,reach*.17,i%2==0?AQUA:VIOLET,.88);
                    if(j%2==0)stroke(knot,knot.add(point(a+.67,7*reach,(i%5-2)*2.1*reach)),.09,WHITE,.71);
                    last=knot;
                }
            }
            coronation(center+1.65,14*reach,t*1.72,reach);
        }
        double density=ease(.08,.24,t)*ease(1,.87,t);
        for(int i=0;i<420;i++) {
            double f=(t*(.53+(i%7)*.057)+i*.618033)%1;
            double a=i*2.399963+4.21*inward+f*1.36;
            double r=(9+32*f)*k*(1-inward)+explode*(4+i%29);
            double dy=((i%31)-15)*.22*(1-inward)+explode*(i%32-10);
            Vec3 p=point(a,r,center+dy+(1-explode)*explode*32);
            double size=(.12+(i%8)*.056)*(k+explode*.53);
            Vec3 trail=p.add(point(a,-size*3,size*5));
            if(i%5==0)gem(p,trail,size,.48,VIOLET,WHITE,density,a);
            else stroke(p,trail,(.047+i%3*.016)*(k+explode*.57),i%3==0?WHITE:AQUA,density);
        }
        if(t>.31){
            double glow=ease(.32,.62,t)*ease(.88,.7,t);
            double size=(3.6+Math.sin(t*54)*.52)*(1+2*explode)*k;
            gem(core.add(0,-size*1.74,0),core.add(0,size*1.74,0),size,.5,BLUE,WHITE,glow,t*14);
            for(int i=0;i<6;i++) {
                double a=t*19+i*TAU/6;
                stroke(core.add(point(a,.21,0)),core.add(point(a,9*k,i%2==0?.63:-.63)),.014,GOLD,glow);
            }
        }
        if(explode>0){
            double flash=ease(.682,.724,t)*ease(.94,.75,t);
            for(int n=0;n<52;n++){
                double a=n*2.4;
                Vec3 dir=point(a,(34+n%15)*explode,(n%19-9)*4*explode);
                stroke(core.add(dir.scale(.12)),core.add(dir),.065+n%4*.051,n%4==0?GOLD:WHITE,flash);
            }
            nova(t,.682,61,center,WHITE);
            nova(t,.708,53,1.3,AQUA);
            nova(t,.754,49,2.5,VIOLET);
            for(int n=0;n<96;n++){
                double u=ease(.72+n%8*.014,.98,t);
                double a=n*2.39996;
                Vec3 head=point(a,(18+n%29)*u,53-51*u*u);
                stroke(head,head.add(point(a,-1.4,3.1)),.094,n%2==0?MINT:GOLD,u);
            }
        }
    }

    // A personal lunar dial follows the wearer. The gaps leave the hands and weapon visible.
    private void diadem(double time,boolean dark){
        double y=1.53+.037*Math.sin(time*.105);
        double radius=dark?1.04:.78;
        int c=dark?0xff8fd7:0xffdc83;
        double z=-.83;
        for(int i=0;i<60;i++){
            double a=i*TAU/60+time*.009,b=a+TAU/60;
            Vec3 l=new Vec3(Math.cos(a)*radius,y+Math.sin(a)*radius,z);
            Vec3 r=new Vec3(Math.cos(b)*radius,y+Math.sin(b)*radius,z);
            if(dark){
                Vec3 center=new Vec3(0,y,z-.04);
                quad(l,r,center,center,0x692988,0x160a3d,.27,.59);
            }
            if(i%5!=0)stroke(l,r,.009,c,.88);
            if(i%5==0){
                Vec3 tip=l.add(.16*Math.cos(a),.16*Math.sin(a),0);
                gem(l,tip,.037,.38,dark?VIOLET:AQUA,WHITE,.92,a);
            }
        }
        if(dark)rosette(y,radius*1.19,-time*.017,.58,true);
    }
}
