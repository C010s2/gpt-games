package io.github.n1ming.iceworld.wardens;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;
import static java.lang.Math.*;

@Mod.EventBusSubscriber(modid=IceWorld.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class WardenRenderer extends MobRenderer<Sentinel,WardenRenderer.Rig> {
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){
        for(int n=0;n<4;n++){
            int kind=n;
            e.registerEntityRenderer(Wardens.TYPES.get(n).get(),c->new WardenRenderer(c,kind));
        }
    }
    private WardenRenderer(EntityRendererProvider.Context c,int kind){super(c,new Rig(kind),Wardens.WIDTH[kind]*.56f);}
    @Override public ResourceLocation getTextureLocation(Sentinel mob){return IceWorld.id("textures/entity/"+Wardens.IDS[mob.kind()]+".png");}
    @Override protected float getFlipDegrees(Sentinel m){return 0;}
    @Override public void render(Sentinel mob,float yaw,float partial,PoseStack pose,
                                 net.minecraft.client.renderer.MultiBufferSource buffers,int light){
        super.render(mob,yaw,partial,pose,buffers,light);
        WardenArts.show(mob,partial,pose,buffers);
    }

    static final class Rig extends EntityModel<Sentinel>{
        // A fixed cube UV unwrap per material keeps metallic highlights legible on narrow ornaments.
        final ModelPart.Cube[] chips=new ModelPart.Cube[16];
        final int kind;
        private final Map<Integer,List<Chip>> bones=new LinkedHashMap<>();
        record Chip(int color,float x,float y,float z,float w,float h,float d,float rx,float ry,float rz){}
        int bone;
        Rig(int k){
            kind=k;
            for(int i=0;i<16;i++)chips[i]=new ModelPart.Cube(i%4*32,i/4*16,-4,-4,-4,8,8,8,0,0,0,false,128,64,EnumSet.allOf(Direction.class));
            switch(k){case 0->dragon();case 1->bell();case 2->rose();default->spider();}
        }
        // Authoring axes are right, up, back. 30 units equal the boss height.
        void b(int m,double x,double y,double z,double w,double h,double d){b(m,x,y,z,w,h,d,0,0,0);}
        void b(int m,double x,double y,double z,double w,double h,double d,double rx,double ry,double rz){
            bones.computeIfAbsent(bone,k->new ArrayList<>()).add(new Chip(m,(float)x,(float)-y,(float)z,(float)w*2,(float)h*2,(float)d*2,(float)toRadians(rx),(float)toRadians(ry),(float)toRadians(rz)));
        }
        void gem(int m,double x,double y,double z,double q){
            b(10,x,y,z,q,q,q*.35,0,0,45);
            b(m,x,y,z-q*.24,.71*q,.71*q,q*.27,0,0,45);
            b(15,x,y,z-q*.41,.28*q,.28*q,q*.15,0,0,45);
        }
        void dragon(){
            b(1,0,12,1,15,13,25);b(2,0,14,-5,17,12,14);b(7,0,9,-7,12,7,12);
            b(3,0,17,-9,11,11,10,-24,0,0);
            for(int i=0;i<8;i++){
                b(4,0,18,10-2.7*i,14,.95,1.95,-19,0,0);
                b(6,0,19,10-2.7*i,2.8,5+i*.28,1.6,28,0,0);
                b(14,0,21.5+i*.14,11-2.7*i,1.2,2.9,.99,28,0,0);
            }
            for(int s:new int[]{-1,1}){
                for(int i=0;i<6;i++){
                    b(3,s*7.42,13,11-3.8*i,1.34,9,3.3,-19,0,s*6);
                    b(13,s*8.21,13,11-3.8*i,.56,6.8,.63,-24,0,s*6);
                }
                bone=20+(s+1)/2;
                for(int i=0;i<6;i++){
                    b(5,s*(11.8+2.62*i),19.7+i*.82,3-i*.64,3.21,1,23-i*1.25,-6,0,-s*18);
                    b(13,s*(11.8+2.62*i),20.29+i*.82,3-i*.64,.63,.63,22-i*1.24,-6,0,-s*18);
                    b(10,s*(11.8+2.62*i),21+i*.71,-8,3.38,1.45,1.85,0,0,-s*18);
                }
                b(3,8*s,20,-6,4,5,12,12,0,0);
                for(int i=0;i<3;i++)b(9,s*(12+i*5.9),23+i*1.1,-8,1.42,5,1.5,36,0,0);
                for(int row=0;row<2;row++){
                    bone=10+row*2+(s+1)/2;
                    int z=row*16-7;
                    b(3,8*s,10,z,5.6,10,6,12,0,-s*8);b(1,9*s,5,z,4.7,7,5);
                    b(10,9*s,5,z,5.33,1.3,5.3);b(2,9*s,2,z-1,5.8,4,8);
                    for(int i=-1;i<=1;i++)b(9,9*s+i*1.77,1.35,z-5.6,1.45,2.38,3.1,18,0,0);
                }
                bone=0;
            }
            bone=1;
            b(2,0,20,-15,14,11,11);b(3,0,19,-22,10,6,9);b(1,0,17,-24,11,2,7);
            b(13,0,15,-21,8,2.5,11);gem(14,0,24,-20.6,3.9);
            for(int s:new int[]{-1,1}){
                b(0,s*4.5,21,-20.53,4.7,2.76,.8,0,0,-s*19);
                b(14,s*4.17,21,-21.08,3.55,1.42,.66,0,0,-s*19);
                b(0,s*4.1,21,-21.48,.46,1.61,.4);
                b(4,s*4.6,22.84,-20.05,6.44,1.75,3.2,0,0,-s*19);
                b(0,s*2.8,20,-26.46,2.32,1.3,.51);
                b(10,s*5,25,-14,4.73,2.53,5);
                b(8,s*6,26,-11,3.2,6,4,45,0,-s*21);
                b(9,s*7.2,28.3,-8,2.25,4.9,2.25,38,0,-s*12);
                for(int i=0;i<3;i++){
                    b(4,s*(7.6+i*1.44),18+i*2,-14,2,3.5,9,21,0,-s*28);
                    b(9,s*4.47,15.39,-24+i*2.61,1.11,2.92-i*.32,1.35);
                }
            }
            bone=2;b(3,0,13.98,-20.5,9,2.38,12);b(7,0,12.87,-20,7,1.19,9);
            bone=3;
            for(int i=0;i<6;i++){
                int z=14+3*i;
                b(2,0,11-i*.6,z,9-i*1.28,8-i*.98,4,-11,0,0);
                b(14,0,15-i*.91,z,1.6,3,1.47,27,0,0);
            }
        }
        void bell(){
            b(0,0,15,0,8,11,5);b(2,0,17,0,10,6,6);
            b(1,0,10,0,10,4,6);b(10,0,12,0,11,1.4,6.5);gem(14,0,12,-3.46,2.9);
            for(int i=0;i<5;i++)b(11,0,14+i,-3.08,3.7+i,.42,.7);
            for(int s:new int[]{-1,1}){
                bone=s<0?10:11;
                b(1,3*s,6,0,4.21,10,4.21);b(3,3*s,3,-.47,4.46,6,5.24);
                b(0,3*s,.7,-.77,4.82,1.4,6.13);gem(13,s*3,5,-3.21,2.32);
                for(int i=0;i<3;i++)b(10,3*s,1.26+i,0,4.61,.36,5.64);
                bone=20+(s+1)/2;
                b(2,s*7,14,0,4,10,4);b(4,s*7.4,18.7,0,5.6,5,6.4,0,0,-s*13);
                b(10,s*7.4,20.42,0,5.88,.91,6.62,0,0,-s*13);
                b(3,s*7.4,11,0,4.91,6,5);gem(14,s*7.42,11,-2.65,2.5);
                for(int i=0;i<3;i++){
                    b(10,s*(6.37+i*1.45),21+i*.4,0,.71,3.41,2,0,0,-s*19);
                    b(8,s*7.4+(i-1)*1.22,7.64,-.5,.95,2.4,3.4);
                }
                if(s<0){
                    b(1,-10,11,-2,1.22,21,1.22,0,0,-11);
                    b(8,-12.47,20.57,-2,6.25,5,4.4,0,0,-11);
                    gem(13,-12.47,20.57,-4.3,2.64);
                    b(10,-8.55,8.83,-1.1,4.8,1.18,2.13);
                }else{
                    for(int i=0;i<6;i++)b(i%2==0?8:10,9.82,8.52-i*.94,0,.71,1.17,1.4,0,45*(i%2),0);
                    b(10,9.82,2.73,0,2.87,2.87,2.87,0,0,45);
                }
            }
            bone=1;
            // Bell as a hollow helmet, alternating raised ribs and patina in the bronze.
            b(1,0,24,0,7,8,7);
            for(int i=0;i<4;i++)b(3,0,26-i*.97,0,7+i,1.32,7+i);
            b(10,0,21,0,12,1.39,12);b(2,0,21.95,0,11,1,11);
            b(10,0,27,0,7.45,1.36,7.45);b(4,0,28.63,0,3,3,1,0,0,45);
            for(int i=0;i<12;i++){
                double a=i*PI/6;
                b(11,4.49*sin(a),24.6,4.49*cos(a),.43,5.25,.76,17,-i*30,0);
                b(13,5.87*sin(a),21,5.87*cos(a),.83,.71,.74,0,-i*30,0);
            }
            b(0,0,23.8,-5.07,6.1,1.71,1.11);
            for(int s:new int[]{-1,1})b(14,s*1.5,23.8,-5.74,2.23,.58,.41,0,0,-s*9);
            gem(15,0,25.5,-4.6,1.29);
            bone=3;b(10,0,21,-4.33,.51,4.23,.51);b(11,0,18.36,-4.33,1.83,1.83,1.83,0,0,45);
        }
        void rose(){
            b(1,0,16,0,7.25,11,4.31);b(3,0,19,0,8,5,4.81);b(10,0,12,0,8,1,5);
            gem(13,0,18,-2.91,3.1);gem(14,0,12,-2.77,1.85);
            for(int s:new int[]{-1,1}){
                for(int i=0;i<4;i++)b(12,s*(1.62+i*.46),13.5+i*.87,-2.36,1.65,.45,.69,0,0,-s*27);
                bone=s<0?10:11;
                b(0,2.45*s,6,0,3.42,12,3.73);b(4,2.45*s,3,-.55,3.58,6,4.86);
                b(10,2.45*s,5,0,3.75,1,4.6);gem(13,2.45*s,5.3,-2.64,1.71);
                bone=20+(s+1)/2;
                b(4,s*5.63,16,0,3.29,10.5,3.57);b(6,s*5.63,10,0,3.7,4,4.16);b(10,s*5.63,11.71,0,3.76,.71,4.21);
                for(int i=0;i<4;i++)b(i%2==0?4:8,s*(5.6+i*.66),20.05+i*.6,0,1.73,3.8,5,0,0,-s*(15+10*i));
                if(s<0){
                    b(7,-7.52,12,-1,.94,24,.94);b(10,-7.52,11,-1,1.3,5,1.22);
                    for(int i=0;i<8;i++){
                        double a=PI*i/4;
                        b(i%2==0?5:4,-7.52+2.8*sin(a),25+2.8*cos(a),-1,1.47,4.6,2.6,0,0,45*i);
                    }
                    gem(13,-7.52,25,-2,3);
                }
                bone=3;
                for(int i=0;i<3;i++){
                    b(i%2==0?2:4,s*(5.48+i*1.44),7.5,1.4+i*1.21,3.6,10+i*1.15,2.2,-12,0,s*(18+i*6));
                    b(10,s*(6.68+i*1.85),3.4,2.4+i*1.21,3.7,.6,2.41,-12,0,s*(18+i*6));
                }
                for(int i=0;i<6;i++){
                    double a=i*.47;
                    double x=s*(6+6*sin(a)),y=19+8*cos(a);
                    b(7,x,y,3.9,1.14,4.1,1.49,0,0,s*(90-i*27));
                    b(i%2==0?14:10,x+s*1.04,y+.62,4,.87,3,.86,0,0,-s*55);
                }
                bone=0;
            }
            bone=1;b(6,0,25,0,7.72,7.52,7.4);b(1,0,28.46,0,8.31,2.38,8);
            b(1,0,23.9,3.34,8.3,11,2.33);b(5,0,22.79,-3.8,.95,.34,.24);
            for(int s:new int[]{-1,1}){
                b(1,s*3.87,23.7,-.55,1.55,9.45,7);b(0,s*1.73,25,-3.81,2.14,1.39,.55,0,0,-s*8);
                b(13,s*1.35,24.94,-4.14,.79,.97,.24);b(15,s*1.18,25.18,-4.3,.35,.35,.24);
                b(7,s*1.98,27.11,-3.34,4.72,1.16,1.51,0,0,-s*17);
                for(int i=0;i<3;i++){
                    b(10,s*(1+i*1.97),28.18+i*.38,-3.1,.72,3,1.1,0,0,-s*(15+i*11));
                    b(4,s*(1+i*1.97),28.02+i*.33,-3.75,1.65,1.65,1.65,0,0,45);
                    b(13,s*(1+i*1.97),28.02+i*.33,-4.69,.81,.81,.41,0,0,45);
                }
                b(10,s*4.42,21.81,-4,.32,3,.42);gem(14,s*4.42,20.04,-4,1.11);
            }
        }
        void spider(){
            b(1,0,10,0,15,10,19);b(2,0,14,10,19,16,17);b(3,0,16,11,17,14,17);
            b(4,0,14,18,13,13,5,0,0,45);
            for(int i=0;i<9;i++){
                double a=PI*2*i/9;
                b(4,9*sin(a),16+8*cos(a),10,2.71,2.52,12,0,0,40*i);
                b(14,9.7*sin(a),16+8.7*cos(a),10,.72,1.52,13,0,0,40*i);
            }
            for(int s:new int[]{-1,1}){
                for(int i=0;i<3;i++){
                    b(4,s*(2+i*2.81),25.2-i*1.52,9.4,2.95,10-i*1.8,3.9,-16,0,-s*(11+i*14));
                    b(13,s*(2+i*2.81),25.2-i*1.52,7.52,1.47,10.24-i*1.8,1.58,-16,0,-s*(11+i*14));
                }
                for(int i=0;i<4;i++){
                    bone=10+i*2+(s+1)/2;
                    double z=-8+5.36*i;
                    b(1,s*13,14,z,16,3.76,3.76,0,0,-s*24);
                    b(14,s*13,15,z,16,1.16,3.89,0,0,-s*24);
                    b(3,s*21.12,17.55,z,5,5,5,0,0,45);
                    gem(13,s*21.12,17.55,z-2.6,2.69);
                    b(1,s*23.4,10,z,3.31,16,3.13,0,0,s*16);
                    b(4,s*23.4,10,z-1.44,2.24,12.41,1.76,0,0,s*16);
                    b(13,s*25.45,3.12,z,1.91,6.36,2.54,0,0,s*6);
                }
                bone=0;
            }
            bone=1;b(2,0,11,-10,13.8,10,9);b(0,0,11,-14.63,13,7,1.6);
            gem(14,0,15.91,-14.4,3.62);
            for(int s:new int[]{-1,1}){
                for(int i=0;i<3;i++)gem(i==0?13:14,s*(1.89+i*1.91),10+i*1.36,-15.46,2.32-i*.36);
                b(4,s*5,16,-11,3.22,8,4.41,0,0,-s*22);
                bone=s<0?20:21;
                b(2,s*4.11,7,-15,3.28,5.82,5.34,0,0,-s*21);
                b(9,s*3.5,4,-16,1.91,5.42,2.5,0,0,-s*31);
                bone=1;
            }
        }

        float age,walk,cast,in,out,impact;
        int strike;
        boolean entering,dying;
        static float smooth(double a,double b,double t){float q=(float)Mth.clamp((t-a)/(b-a),0,1);return q*q*(3-2*q);}
        @Override public void setupAnim(Sentinel m,float step,float speed,float t,float yaw,float pitch){
            float p=Mth.clamp(t-m.tickCount,0,1);
            age=t;walk=Mth.cos(step*.63f)*speed;cast=m.castProgress();
            entering=m.inArrival();dying=m.isDeadOrDying();
            strike=m.castId();
            impact=0;
            if(m.castClock()<0 && !dying){
                float follow=10+m.castClock()+p;
                cast=1-smooth(0,4,follow);
                impact=smooth(0,3,follow)*smooth(10,4,follow);
            }
            in=entering?(m.arrivalTicks()+p)/m.arrivalDuration():1;
            out=dying?(m.departureTicks()+p)/m.departureDuration():0;
        }
        private static void turn(PoseStack p,double x,double y,double z,double rx,double ry,double rz){
            p.translate(x,-y,z);
            if(rx!=0)p.mulPose(Axis.XP.rotation((float)rx));
            if(ry!=0)p.mulPose(Axis.YP.rotation((float)ry));
            if(rz!=0)p.mulPose(Axis.ZP.rotation((float)rz));
            p.translate(-x,y,-z);
        }
        private void animate(PoseStack p,int n) {
            float end=smooth(.3,.93,out),reveal=smooth(.05,.69,in),pulse=Mth.sin(age*.147f);
            int side=(n&1)==0?-1:1;
            if(impact>0){
                if(kind==0 && (n==1 || n==2))turn(p,0,16,-9,.52*impact,0,0);
                if(kind==0 && n==3 && strike==2)turn(p,0,11,12,0,-1.07*impact,0);
                if(kind==1 && n>=20)turn(p,side*7,18,0,.92*impact,0,side*.36*impact);
                if(kind==2 && n>=20)turn(p,side*5.6,20,0,-.83*impact,0,-side*.91*impact);
                if(kind==3 && n>=10 && n<20)turn(p,6*side,12,0,0,0,.35*impact*side);
            }
            switch(kind){
                case 0 -> {
                    if(n==1||n==2)turn(p,0,16,-9,.07*pulse-.46*cast-.44*(1-reveal)+.53*end,0,0);
                    if(n==2)turn(p,0,15,-15,.14+.42*cast+.27*(1-reveal),0,0);
                    if(n==3)turn(p,0,11,12,0,.27*sin(age*.14),0);
                    if(n>=20)turn(p,side*6,18,-6,0,0,side*(.25*pulse-.62*cast-.51*(1-reveal)+.81*end));
                    if(n>=10&&n<20)turn(p,side*8,13,0,(n==10||n==13?1:-1)*walk*.68,0,0);
                }
                case 1 -> {
                    if(n==1)turn(p,0,26,0,0,.12*pulse,.14*pulse+.27*cast);
                    if(n==3)turn(p,0,20,0,0,0,-.52*pulse);
                    if(n>=20)turn(p,side*7,18,0,n==20?-.76*cast:-.23*cast,0,-side*(.11+.36*cast+.61*(1-reveal)));
                    if(n==10||n==11)turn(p,3*side,10,0,.59*side*walk,0,0);
                    if(dying)p.translate(side*end*(n==1?0:7),-end*(n==1?14:1),0);
                }
                case 2 -> {
                    if(n==1)turn(p,0,22,0,.11*pulse+.53*(1-reveal),.18*sin(age*.12),0);
                    if(n==3)turn(p,0,20,4,.12+.13*sin(age*.079),0,0);
                    if(n==10||n==11)turn(p,side*2.45,11,0,side*(.07+walk*.79),0,0);
                    if(n>=20)turn(p,side*5.6,20,0,n==20?-.32*cast:-.85*cast,0,-side*(.24+.48*cast+.52*end));
                }
                default -> {
                    if(n>=10&&n<20) {
                        int i=(n-10)/2;
                        double phase=age*.22+i*2.34;
                        turn(p,6*side,12,-8+5.36*i,0,side*(.55-i*.36+.087*sin(phase)),side*(.09*cos(phase)*walk+.54*end-.28*cast));
                    }
                    if(n>=20)turn(p,side*4,8,-14,.19*pulse,0,-side*(.15*pulse+.51*cast));
                    if(n==1)turn(p,0,11,-9,.09*pulse-.33*cast,0,0);
                }
            }
        }
        @Override public void renderToBuffer(PoseStack p,VertexConsumer vc,int light,int overlay,float r,float g,float b,float alpha){
            if(out>.995f)return;
            p.pushPose();
            p.translate(0,1.501,0);
            float size=Wardens.HEIGHT[kind]/30;
            p.scale(size,size,size);
            float fade=smooth(.58,.99,out),rise=1-smooth(.03,.69,in);
            switch(kind){
                case 0 -> {
                    p.translate(0,-rise*48,0);
                    p.mulPose(Axis.XP.rotation(-rise*.38f));
                    p.translate(0,0,-fade*12);
                }
                case 1 -> {
                    p.translate(0,-rise*28,0);
                    p.mulPose(Axis.YP.rotation(rise*1.8f));
                }
                case 2 -> {
                    p.translate(0,-(1.43+.48*sin(age*.14)+fade*34),0);
                    p.mulPose(Axis.YP.rotation((rise+fade)*Mth.TWO_PI));
                }
                case 3 -> {
                    p.translate(0,-rise*68,0);
                    p.mulPose(Axis.ZP.rotation(.14f*rise*Mth.cos(age*.18f)));
                }
            }
            for(var bone:bones.entrySet()){
                p.pushPose();animate(p,bone.getKey());
                int i=0;
                for(Chip c:bone.getValue()){
                    i++;
                    float split=smooth(.38+.01*(i%18),.82+.01*(i%17),out);
                    float h=kind==2?smooth(.015+.007*(i%25),.43+.009*(i%16),in):1;
                    float shrink=h*(1-split);
                    if(shrink<.02f)continue;
                    p.pushPose();
                    p.translate(c.x,c.y,c.z);
                    if(dying){
                        double a=i*2.39996;
                        switch(kind){
                            case 0 -> p.translate(split*10*cos(a),split*(-c.y-1-12*(1-split)),split*9*sin(a));
                            case 1 -> p.translate(0,split*(bone.getKey()==1?-7:-c.y),0);
                            case 2 -> p.translate(split*17*cos(a+age*.2),-24*split,split*17*sin(a+age*.2));
                            case 3 -> p.translate(split*23*cos(a),-split*20,split*23*sin(a));
                        }
                        p.mulPose(Axis.YP.rotation((float)a*split*.28f));
                    }
                    if(c.rx!=0)p.mulPose(Axis.XP.rotation(c.rx));
                    if(c.ry!=0)p.mulPose(Axis.YP.rotation(c.ry));
                    if(c.rz!=0)p.mulPose(Axis.ZP.rotation(c.rz));
                    p.scale(c.w*shrink,c.h*shrink,c.d*shrink);
                    chips[c.color].compile(p.last(),vc,c.color>=13||split>.05f?LightTexture.FULL_BRIGHT:light,overlay,r,g,b,alpha);
                    p.popPose();
                }
                p.popPose();
            }
            p.popPose();
        }
    }
}
