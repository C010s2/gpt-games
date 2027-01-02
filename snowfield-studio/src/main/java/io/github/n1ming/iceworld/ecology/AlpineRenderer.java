package io.github.n1ming.iceworld.ecology;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PathfinderMob;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import io.github.n1ming.iceworld.ecology.Ecology.Species;
import static io.github.n1ming.iceworld.ecology.Ecology.Species.*;

@net.neoforged.fml.common.EventBusSubscriber(modid=Ecology.MOD,value=Dist.CLIENT,bus=net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class AlpineRenderer extends MobRenderer<PathfinderMob,AlpineRenderer.Model>{
    private final ResourceLocation texture;
    private static ModelLayerLocation layer(Species k){
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Ecology.MOD,k.id),"main");
    }
    @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){
        for(Species k:Species.values())e.registerLayerDefinition(layer(k),()->AlpineMeshes.make(k));
    }
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){
        Ecology.TYPES.forEach((k,t)->e.registerEntityRenderer(t.get(),ctx->new AlpineRenderer(ctx,k)));
    }
    private AlpineRenderer(EntityRendererProvider.Context ctx,Species k){
        super(ctx,new Model(ctx.bakeLayer(layer(k)),k),k.w*.52f);
        texture=ResourceLocation.fromNamespaceAndPath(Ecology.MOD,"textures/entity/"+k.id+".png");
    }
    @Override public ResourceLocation getTextureLocation(PathfinderMob e){return texture;}
    @Override protected void scale(PathfinderMob e,PoseStack pose,float partial){
        if(e.isBaby())pose.scale(.5f,.5f,.5f);
    }

    static final class Model extends HierarchicalModel<PathfinderMob>{
        private final ModelPart root,head,body,tail,snout,left,right;
        private final ModelPart[] legs=new ModelPart[8];
        private final Species kind;
        private ModelPart optional(String name){return root.hasChild(name)?root.getChild(name):null;}
        Model(ModelPart r,Species k){
            root=r;kind=k;head=root.getChild("head");body=root.getChild("body");
            tail=optional("tail");snout=optional("snout");
            left=optional("wing0");right=optional("wing1");
            for(int i=0;i<8;i++)legs[i]=optional("leg"+i);
        }
        @Override public ModelPart root(){return root;}
        private void wings(float spread){left.zRot=spread;right.zRot=-spread;}
        @Override public void setupAnim(PathfinderMob e,float step,float speed,float age,float yaw,float pitch){
            root.resetPose();
            head.resetPose();body.resetPose();
            if(tail!=null)tail.resetPose();
            if(snout!=null)snout.resetPose();
            if(left!=null){left.resetPose();right.resetPose();}
            float t=age+e.getId()%31,idle=Mth.sin(t*.12f),hit=Mth.sin(Mth.PI*attackTime);
            float gait=Mth.cos(step*(kind.w>1.5?.47f:kind.w<.7?1.1f:.74f))*speed;
            float threat=e.isAggressive()?1:0;
            head.xRot=Mth.clamp(pitch,-28,28)*Mth.DEG_TO_RAD+idle*.04f;
            head.yRot=Mth.clamp(yaw,-42,42)*Mth.DEG_TO_RAD;
            body.y+=idle*.13f;
            if(tail!=null)tail.yRot=idle*.19f;
            if(kind.flies)root.y+=Mth.sin(t*.21f)*.65f;
            for(int i=0;i<8&&legs[i]!=null;i++){
                var leg=legs[i];
                leg.resetPose();
                leg.xRot=((i+i/2)%2==0?1:-1)*gait*.89f;
            }
            switch(kind){
                case AMBER_BEE -> {
                    wings(.48f+Mth.sin(t*2.24f)*.99f);
                    for(int i=0;i<6;i++)legs[i].xRot=.32f+.27f*Mth.cos(t*.27f+i);
                }
                case CRYSTAL_HUMMINGBIRD,PLUM_FINCH -> {
                    boolean tiny=kind==CRYSTAL_HUMMINGBIRD;
                    wings(.22f+Mth.sin(t*(tiny?2.47f:1.1f))*(tiny?1.24f:.86f));
                    tail.xRot=.23f*idle;
                    head.zRot=Mth.sin(t*.16f)*(tiny?.13f:.22f);
                    legs[0].xRot=legs[1].xRot=.88f;
                }
                case AURORA_SQUIRREL -> {tail.xRot=.22f*idle+.21f*speed;tail.yRot+=.11f*Mth.sin(t*.44f);}
                case CANDLE_MOLE -> {head.y+=.32f*Mth.sin(t*.3f);head.xRot+=.17f*speed;}
                case LANTERN_TOAD -> {
                    float jump=e.onGround()?0:1;
                    for(int i=0;i<4;i++) legs[i].xRot=i<2?-.74f*jump:.93f*jump;
                    body.y+=.22f*idle;
                }
                case FROST_ALPACA,SENTINEL_ELK -> {
                    head.xRot+=.14f*Math.abs(gait)+.55f*hit;
                    head.zRot=.069f*idle;
                    tail.xRot=.34f*idle;
                }
                case SNOW_MANTA,VOID_RAY -> {
                    wings(.1f+.59f*Mth.sin(t*(kind==VOID_RAY?.26f:.16f)));
                    tail.xRot=.32f*Mth.sin(t*.18f-.9f);
                    head.z-=1.6f*hit;
                }
                case FROST_MAMMOTH -> {
                    head.yRot*=.44f;head.xRot*=.42f;
                    snout.x-=8*head.yRot;snout.y+=8*head.xRot;
                    snout.xRot=.21f*Mth.sin(t*.083f)-.94f*hit;
                    snout.zRot=.19f*Mth.sin(t*.107f);
                }
                case RIME_BOAR,GLACIER_RHINO -> {
                    head.xRot+=.34f*threat-hit*.75f;
                    head.z-=hit*(kind==RIME_BOAR?1.72f:2.84f);
                    body.zRot=.044f*gait;
                }
                case EMBER_LYNX -> {
                    tail.yRot=.5f*Mth.sin(t*.3f);
                    if(!e.onGround())for(int i=0;i<4;i++)legs[i].xRot=i<2?-1.08f:.72f;
                }
                case CRYSTAL_TORTOISE -> {
                    head.z+=e.hurtTime>0?2.94f:-2*hit;
                    head.yRot*=.62f;tail.xRot=idle*.13f;
                }
                case POLAR_WALRUS -> {
                    legs[0].xRot=gait*.24f;legs[1].xRot=-gait*.24f;
                    legs[0].zRot=.43f*gait;legs[1].zRot=-.43f*gait;
                    tail.xRot=.23f*Mth.sin(t*.13f);head.xRot-=.6f*hit;
                }
                case SNOW_YETI -> {
                    wings(.12f+.31f*hit);
                    left.xRot=-.26f-gait*.63f-1.45f*hit;
                    right.xRot=-.26f+gait*.63f-1.98f*hit;
                    head.y+=Math.abs(gait)*.74f;
                }
                case RIFT_WYVERN -> {
                    wings(.15f+.81f*Mth.sin(t*.33f));
                    tail.yRot=.36f*Mth.sin(t*.2f);head.xRot-=.35f*hit;
                    legs[0].xRot=legs[1].xRot=.71f+idle*.13f;
                }
                case SHARD_SPIDER,HAIL_SCORPION -> {
                    for(int i=0;i<8;i++){
                        int s=i%2==0?-1:1;
                        float phase=i/2*2.3f+step*.87f;
                        legs[i].xRot=0;
                        legs[i].yRot=s*(.72f-.48f*(i/2))+.33f*speed*Mth.cos(phase);
                        legs[i].zRot=s*Math.max(0,-s*Mth.sin(phase))*(-.49f)*speed;
                    }
                    tail.xRot=kind==HAIL_SCORPION?.21f*idle+1.15f*hit:.09f*idle;
                    if(left!=null){left.yRot=-.29f*hit;right.yRot=.29f*hit;}
                }
                case BLIND_WORM -> {
                    body.zRot=.11f*Mth.sin(t*.19f);
                    head.x=body.zRot*10;
                    head.y+=2.21f*hit;
                    left.x=left.getInitialPose().x+head.x;right.x=right.getInitialPose().x+head.x;
                    wings(-.11f-.23f*idle);
                }
                case POLAR_WITCH,FROST_REAPER -> {
                    wings(.14f+.04f*idle);
                    left.xRot=-.19f-.12f*gait-.22f*threat-.84f*hit;
                    right.xRot=.56f*gait-.23f-threat*(kind==POLAR_WITCH?1.23f:.56f)-.35f*hit;
                    left.yRot=hit*.82f;head.zRot=.04f*idle;
                }
                case CROWN_MIMIC -> {
                    body.y=body.getInitialPose().y;
                    head.yRot=0;
                    head.xRot=-threat*(.83f+idle*.16f-hit*.66f);
                    tail.visible=e.isAggressive();
                    tail.xRot=-.18f-.14f*Mth.cos(t*.39f);
                    if(!tail.visible)for(int i=0;i<4;i++)legs[i].xRot=0;
                }
            }
        }
    }
}
