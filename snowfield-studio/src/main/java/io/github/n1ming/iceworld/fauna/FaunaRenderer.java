package io.github.n1ming.iceworld.fauna;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.n1ming.iceworld.fauna.Fauna.Kind;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@net.neoforged.fml.common.EventBusSubscriber(modid=Fauna.MOD,value=Dist.CLIENT,bus=net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class FaunaRenderer extends MobRenderer<SnowAnimal,FaunaRenderer.Model> {
    private final ResourceLocation skin;

    private static ModelLayerLocation layer(Kind kind) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Fauna.MOD,kind.id),"main");
    }

    @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (Kind kind:Kind.values())
            event.registerLayerDefinition(layer(kind),()->AnimalMeshes.make(kind.id));
    }

    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        Fauna.TYPES.forEach((kind,entity)->event.registerEntityRenderer(entity.get(),context->new FaunaRenderer(context,kind)));
    }

    private FaunaRenderer(EntityRendererProvider.Context context,Kind kind) {
        super(context,new Model(context.bakeLayer(layer(kind))),kind.width*.58f);
        skin=ResourceLocation.fromNamespaceAndPath(Fauna.MOD,"textures/entity/"+kind.id+".png");
    }

    @Override public ResourceLocation getTextureLocation(SnowAnimal entity) { return skin; }
    @Override protected void scale(SnowAnimal mob,PoseStack pose,float partial) {
        if (mob.isBaby()) pose.scale(.5f,.5f,.5f);
    }

    static final class Model extends HierarchicalModel<SnowAnimal> {
        private final ModelPart root,head,tail,body;
        private final ModelPart[] legs=new ModelPart[4];
        Model(ModelPart root) {
            this.root=root;
            head=root.getChild("head");
            body=root.getChild("body");
            tail=root.getChild("tail");
            for(int i=0;i<4;i++) legs[i]=root.getChild("limb"+i);
        }
        @Override public ModelPart root() { return root; }
        @Override public void setupAnim(SnowAnimal mob,float step,float speed,float age,float yaw,float pitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            head.xRot=Mth.clamp(pitch,-33,33)*Mth.DEG_TO_RAD;
            head.yRot=Mth.clamp(yaw,-59,59)*Mth.DEG_TO_RAD;
            float idle=Mth.sin(age*.105f);
            float swing=Mth.cos(step*.7f)*speed;
            float hit=Mth.sin(Mth.PI*attackTime);
            tail.yRot+=.2f*idle;
            body.y+=.08f*idle;
            head.xRot+=.032f*idle;
            switch (mob.kind()) {
                case AURORA_CRANE, CROWN_PENGUIN -> {
                    boolean crane=mob.kind()==Kind.AURORA_CRANE;
                    boolean flying=crane && !mob.onGround() && !mob.isInWater();
                    float stepSwing=Mth.cos(step*(crane?.75f:1.24f))*speed;
                    float flap=flying?1.4f+.71f*Mth.sin(age*1.04f):.11f+.048f*idle;
                    if (mob.isInWater()) flap=.83f+.48f*Mth.cos(age*.56f);
                    legs[0].xRot=flying?1.16f:stepSwing*.87f;
                    legs[1].xRot=flying?1.16f:-stepSwing*.87f;
                    legs[2].zRot+=flap;
                    legs[3].zRot-=flap;
                    if (crane) {
                        head.zRot=.083f*Mth.sin(age*.079f);
                        if (flying) root.y=.43f*Mth.sin(age*1.04f);
                    } else {
                        root.zRot=stepSwing*.103f;
                        root.x=root.zRot*18;
                    }
                }
                case SNOWSHOE_HARE -> {
                    float stretch=mob.onGround()?0:.77f;
                    legs[0].xRot=legs[1].xRot=-stretch+.19f*swing;
                    legs[2].xRot=legs[3].xRot=stretch-.22f*swing;
                    head.zRot=idle*.1f;
                    tail.xRot+=.15f*idle;
                }
                case ICE_SEAL -> {
                    float paddle=mob.isInWater()?.67f*Mth.sin(age*.55f):swing*.54f;
                    legs[0].yRot+=paddle;
                    legs[1].yRot-=paddle;
                    legs[2].xRot+=paddle;
                    legs[3].xRot+=paddle;
                    head.zRot=.09f*idle;
                    head.y+=.22f*idle+.43f*paddle;
                    root.yRot=.1f*paddle;
                    tail.yRot+=.47f*paddle;
                }
                default -> {
                    boolean small=mob.kind()==Kind.PINE_MARTEN || mob.kind()==Kind.MOON_FOX;
                    float stride=small?Mth.cos(step*1.08f)*speed*1.07f:swing*.92f;
                    legs[0].xRot=legs[3].xRot=stride;
                    legs[1].xRot=legs[2].xRot=-stride;
                    head.xRot-=hit*.55f;
                    if (mob instanceof SnowAnimal.Ram ram) root.getChild("fleece").visible=!ram.bare();
                    if (mob.kind()==Kind.MUSK_OX || mob.kind()==Kind.QUARTZ_IBEX) {
                        head.y-=hit*.79f;
                        head.z-=hit*1.58f;
                    }
                    if (mob.kind()==Kind.SNOW_LEOPARD || mob.kind()==Kind.WINTER_WOLF || small) {
                        tail.yRot+=stride*.33f;
                        tail.xRot+=.14f*Mth.cos(age*.091f);
                    }
                }
            }
        }
    }
}
