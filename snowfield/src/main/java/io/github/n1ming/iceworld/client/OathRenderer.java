package io.github.n1ming.iceworld.client;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.world.Ritual;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value=Dist.CLIENT,modid=IceWorld.ID,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class OathRenderer implements BlockEntityRenderer<Ritual.Stone> {
    private static final RenderType SEAL=RenderType.entityTranslucentEmissive(IceWorld.id("textures/entity/snow_seal.png"),false);
    private static final RenderType INLAY=RenderType.entityTranslucentEmissive(IceWorld.id("textures/entity/regalia.png"),false);
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event){
        event.registerBlockEntityRenderer(Ritual.STONE.get(),context->new OathRenderer());
    }
    @Override public int getViewDistance(){return 126;}
    @Override public void render(Ritual.Stone stone,float partial,PoseStack p,MultiBufferSource out,int light,int overlay){
        var state=stone.getBlockState();
        if(stone.getLevel()==null||!state.is(Ritual.ALTAR.get()))return;
        int code=state.getValue(Ritual.INDEX),index=code%3;
        boolean active=state.getValue(Ritual.ACTIVE), center=index==2;
        var court=Ritual.Court.values()[code/3];
        int rgb=court.color, second=court.accent;
        if(center && active)return;
        float t=(stone.getLevel().getGameTime()%24000+partial)*Mth.TWO_PI/240;
        p.pushPose();p.translate(.5,0,.5);
        if(court==Ritual.Court.TUSK){
            horns(p,out.getBuffer(INLAY),t);
            p.popPose();return;
        }
        if(court==Ritual.Court.STAR){
            var seal=out.getBuffer(SEAL);
            circle(p,seal,3.61f,.12f,t,rgb,.88f);
            circle(p,seal,2.29f,.19f,-2*t,second,.78f);
        }
        var vc=out.getBuffer(INLAY);
        if(court==Ritual.Court.CROWN) {
            heraldry(p,vc,index,t);
            if(!active){p.popPose();return;}
        }
        if(active) {
            pillar(p,vc,0,0,.24f,.075f,12,rgb,.85f);
            pillar(p,vc,0,0,.44f,.16f,10,second,.32f);
            // Two arcing streams of light converge on the offering stone.
            for(int i=0;i<44;i++){
                float f=(i/44f+t/Mth.TWO_PI)%1;
                p.pushPose();p.translate((index==0?15:-15)*f,1.56+Math.sin(Math.PI*f)*2.7,7*f);
                shard(p,vc,.077f,.118f,i%2==0?rgb:0xffffff,.8f);p.popPose();
            }
        } else pillar(p,vc,0,0,.12f,.018f,center?9:6,rgb,.37f);
        if(active){p.popPose();return;}
        p.translate(0,(center?2.3:1.74)+.15*Mth.sin(t*3),0);
        p.mulPose(Axis.YP.rotation(t*2));
        float r=center?.51f:.33f;
        shard(p,vc,r,r*2.1f,rgb,.91f);
        shard(p,vc,r*1.22f,r*2.45f,second,.22f);
        for(int i=0;i<6;i++) {
            p.pushPose();
            p.mulPose(Axis.YP.rotation(i*Mth.TWO_PI/6));
            p.translate(r*1.9,.18*Mth.sin(t*4+i*1.1f),0);
            p.mulPose(Axis.ZP.rotation(-.36f));
            shard(p,vc,r*.25f,r*.89f,i%2==0?0xffffff:second,.8f);
            p.popPose();
        }
        for(int k=0;k<2;k++){
            p.pushPose();p.mulPose(Axis.ZP.rotation((k==0?.6f:-.6f)+.15f*Mth.sin(t*2)));
            for(int i=0;i<40;i++){
                float a=i*Mth.TWO_PI/40;
                p.pushPose();p.translate(Mth.sin(a)*r*2.63,0,Mth.cos(a)*r*2.63);
                shard(p,vc,.033f,i%5==0?.14f:.04f,k==0?rgb:second,.85f);p.popPose();
            }
            p.popPose();
        }
        p.popPose();
    }
    private static void spark(PoseStack p,VertexConsumer vc,double x,double y,double z,float r,float h,float a,int color){
        p.pushPose();p.translate(x,y,z);p.mulPose(Axis.ZP.rotation(a));
        shard(p,vc,r,h,color,.89f);p.popPose();
    }
    private static void horns(PoseStack p,VertexConsumer vc,float t) {
        // A skin drum held between two swept tusks, pulsing with a heartbeat.
        for(int side:new int[]{-1,1})for(int n=0;n<28;n++){
            double u=n/27.,a=2.4*u;
            spark(p,vc,side*(.9+Math.sin(a)*1.22),.21+3.42*u,-.52,
                    .31f-.24f*(float)u,.39f-.19f*(float)u,-side*.78f*(float)Math.cos(a),
                    n%7==0?0xc25220:0xd89961);
        }
        float beat=.5f+.5f*Mth.cos(7*t);
        for(int i=0;i<36;i++){
            float a=i*Mth.TWO_PI/36;
            float x=Mth.sin(a),z=Mth.cos(a);
            spark(p,vc,x,.69,z,.16f,.68f,0,i%4==0?0xff9c36:0x7b3a28);
            spark(p,vc,x,1.14,z,.14f,.17f,0,0xffd097);
            spark(p,vc,x*(1+beat),1.19,z*(1+beat),.061f,.08f+beat*.24f,0,0x58ffd4);
        }
        // Drum head and two bronze rims. The altar itself remains the clickable center.
        for(int i=0;i<36;i++){
            float a=i*Mth.TWO_PI/36,b=(i+1)*Mth.TWO_PI/36;
            point(p,vc,0,1.15f,0,0xd09956,.92f);
            point(p,vc,Mth.sin(a),1.15f,Mth.cos(a),0x612e3a,.92f);
            point(p,vc,Mth.sin(b),1.15f,Mth.cos(b),0x612e3a,.92f);
            point(p,vc,0,1.15f,0,0xd09956,.92f);
        }
        for(int i=-2;i<=2;i++)spark(p,vc,i*.23,1.78+.12*beat-.045*Math.abs(i),0,.09f,.84f-.23f*Math.abs(i),0,0xffad46);
    }
    private static void heraldry(PoseStack p,VertexConsumer vc,int index,float t){
        p.translate(0,.08*Mth.sin(t*4),0);
        if(index==2){
            for(int i=0;i<32;i++){
                float a=i*Mth.TWO_PI/32+t;
                spark(p,vc,Mth.sin(a)*1.17,1.74,Mth.cos(a)*1.17,.17f,i%4==0?.91f:.34f,0,i%4==0?0xff4626:0xffcc52);
            }
            spark(p,vc,0,2.26,0,.47f,.94f,0,0xff6a25);
        }else if(index==0) {
            spark(p,vc,0,1.95,0,.32f,1.17f,0,0xa5e7ff);
            spark(p,vc,0,2.99,0,.19f,.84f,Mth.HALF_PI,0xffae33);
            spark(p,vc,0,3.41,0,.15f,.58f,0,0xff7849);
        }else {
            for(int i=-12;i<=12;i++){
                double a=i*.123;
                spark(p,vc,.5-Math.cos(a)*1.32,2.4+Math.sin(a)*1.54,0,.127f,.26f,-(float)a,0xffaf2c);
                spark(p,vc,.38,2.4+.124*i,0,.039f,.12f,0,0x9edbff);
            }
            spark(p,vc,0,2.4,0,.095f,1.54f,Mth.HALF_PI,0xa6f4ff);
            spark(p,vc,-1.34,2.4,0,.23f,.37f,Mth.HALF_PI,0xff7623);
        }
    }
    private static void point(PoseStack p,VertexConsumer vc,float x,float y,float z,int c,float a) {
        vc.vertex(p.last().pose(),x,y,z).color(c>>16&255,c>>8&255,c&255,(int)(255*a))
                .uv(24.5f/128,24.5f/64).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(p.last().normal(),0,1,0).endVertex();
    }
    private static void pillar(PoseStack p,VertexConsumer vc,float x,float z,float r,float end,float h,int c,float a){
        for(int i=0;i<8;i++){
            float u=i*Mth.TWO_PI/8,v=u+Mth.TWO_PI/8;
            point(p,vc,x+r*Mth.cos(u),.3f,z+r*Mth.sin(u),c,a);
            point(p,vc,x+end*Mth.cos(u),h,z+end*Mth.sin(u),c,0);
            point(p,vc,x+end*Mth.cos(v),h,z+end*Mth.sin(v),c,0);
            point(p,vc,x+r*Mth.cos(v),.3f,z+r*Mth.sin(v),c,a);
        }
    }
    private static void shard(PoseStack p,VertexConsumer vc,float r,float h,int c,float a) {
        for(int i=0;i<4;i++){
            float u=i*Mth.HALF_PI,v=u+Mth.HALF_PI;
            point(p,vc,0,h,0,c,a);
            point(p,vc,r*Mth.cos(u),0,r*Mth.sin(u),c,a);
            point(p,vc,0,-h,0,c,.76f*a);
            point(p,vc,r*Mth.cos(v),0,r*Mth.sin(v),c,a*.84f);
        }
    }
    private static void circle(PoseStack p,VertexConsumer vc,float size,float y,float angle,int c,float alpha) {
        p.pushPose();p.mulPose(Axis.YP.rotation(angle));
        for(int i=0;i<4;i++) {
            int u=i>=2?1:0,v=i==1||i==2?1:0;
            vc.vertex(p.last().pose(),(2*u-1)*size,y,(2*v-1)*size).color(c>>16&255,c>>8&255,c&255,(int)(255*alpha))
                    .uv(u,v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(p.last().normal(),0,1,0).endVertex();
        }
        p.popPose();
    }
}
