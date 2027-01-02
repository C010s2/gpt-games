package io.github.n1ming.iceworld.fiends;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

import static io.github.n1ming.iceworld.fiends.Fiends.Kind;
import static io.github.n1ming.iceworld.fiends.Fiends.Kind.*;

@net.neoforged.fml.common.EventBusSubscriber(modid = Fiends.MOD, value = Dist.CLIENT, bus = net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class FiendRenderer extends MobRenderer<CourtFiend, FiendRenderer.Rig> {
    private final ResourceLocation atlas;
    private final int glow;

    private static ModelLayerLocation layer(Kind kind) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Fiends.MOD,kind.id), "main");
    }

    @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (Kind k : Kind.values())
            event.registerLayerDefinition(layer(k), () -> CourtMeshes.build(k));
    }

    @SubscribeEvent public static void bind(EntityRenderersEvent.RegisterRenderers event) {
        for (Kind k : Kind.values())
            event.registerEntityRenderer(Fiends.type(k), context -> new FiendRenderer(context, k));
    }

    private FiendRenderer(EntityRendererProvider.Context context, Kind k) {
        super(context, new Rig(context.bakeLayer(layer(k)),k), k.width * .52f);
        atlas = ResourceLocation.fromNamespaceAndPath(Fiends.MOD,"textures/entity/" + k.id + ".png");
        glow = switch(k) {
            case LUNAR_MOTH, AURORA_JELLY, PRISM_ORACLE -> 12;
            case MIRROR_BLADE, SERAPH_GUARD -> 8;
            case SLAG_SHAMAN, FISSURE_BEETLE -> 5;
            default -> 2;
        };
    }

    @Override public ResourceLocation getTextureLocation(CourtFiend entity) { return atlas; }

    @Override protected int getBlockLightLevel(CourtFiend entity, BlockPos pos) {
        return Math.max(glow, super.getBlockLightLevel(entity, pos));
    }

    static final class Rig extends HierarchicalModel<CourtFiend> {
        private final Kind kind;
        private final ModelPart root, head;
        private final ModelPart[] arms, legs, wings, claws, tendrils;

        Rig(ModelPart root, Kind kind) {
            this.kind = kind;
            this.root = root;
            head = root.hasChild("head") ? root.getChild("head") : null;
            arms = parts("arm");
            legs = parts("leg");
            wings = parts("wing");
            claws = parts("claw");
            tendrils = parts("tendril");
        }

        private ModelPart[] parts(String name) {
            int count = 0;
            while (root.hasChild(name + count)) ++count;
            ModelPart[] result = new ModelPart[count];
            for (int i=0;i<count;i++) result[i]=root.getChild(name+i);
            return result;
        }

        @Override public ModelPart root() { return root; }

        @Override public void setupAnim(CourtFiend entity, float stride, float speed, float age, float yaw, float pitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            float breathe = Mth.sin(age*.105f);
            float slash = Mth.sin(attackTime*Mth.PI);
            float walk = Mth.cos(stride*(legs.length == 6 ? 1.24f : .72f)) * speed;
            if (head != null) {
                head.yRot += Mth.clamp(yaw,-48,48)*Mth.DEG_TO_RAD;
                head.xRot += Mth.clamp(pitch,-27,27)*Mth.DEG_TO_RAD;
            }
            if (kind.flies) root.y -= .7f + breathe*.63f;
            for (int i=0;i<legs.length;i++) {
                float step = ((i/2+i%2)%2 == 0 ? -1 : 1) * walk;
                if (legs.length == 6) {
                    legs[i].yRot += step*.5f;
                    legs[i].zRot += step*(i%2==0?-.4f:.4f);
                } else legs[i].xRot += step*(kind==BASALT_KEEPER?.62f:1.08f);
            }
            for (int i=0;i<arms.length;i++) {
                float raise = i==0 ? 1 : -1;
                arms[i].xRot += raise*(walk*.6f + breathe*.075f);
                if (i==0 || kind==BASALT_KEEPER) arms[i].xRot -= slash*1.55f;
                if (kind==VERMILION_ARCHER && entity.isAggressive()) arms[i].xRot -= .59f;
                if (arms[i].hasChild("wrist")) {
                    ModelPart grip=arms[i].getChild("wrist");
                    if (kind==VERMILION_ARCHER) {
                        grip.xRot=-arms[i].xRot;
                        grip.yRot=-.55f;
                    } else {
                        grip.xRot=-arms[i].xRot+(kind==SLAG_SHAMAN?.64f:1.4f)*slash;
                    }
                }
            }
            for(int i=0;i<wings.length;i++) {
                int sign=i%2==0?-1:1;
                if(kind==LUNAR_MOTH) wings[i].zRot=sign*(-.2f+.88f*Mth.sin(age*.73f));
                else wings[i].yRot+=sign*(.37f*Mth.sin(age*.21f+i/2*.46f)-.17f);
            }
            for(int i=0;i<claws.length;i++) {
                claws[i].yRot += (i==0?-1:1)*(.54f*slash+.06f*breathe);
                claws[i].xRot -= .7f*slash;
            }
            for(int i=0;i<tendrils.length;i++) {
                tendrils[i].xRot = .31f*Mth.sin(age*.22f+i*.8f);
                tendrils[i].zRot = .27f*Mth.cos(age*.26f-i*.8f);
            }
            switch (kind) {
                case PRISM_ORACLE -> {
                    ModelPart crown=root.getChild("crown");
                    crown.yRot=age*.075f;
                    crown.zRot=.17f*breathe;
                }
                case MIRROR_BLADE -> {
                    root.yRot = .4f*breathe;
                    root.zRot = .16f*Mth.cos(age*.15f);
                    // Rotate around the blade's centre, keeping the hilt attached.
                    root.xRot=1.26f*slash;
                    root.y -= 12*(1-Mth.cos(root.xRot));
                    root.z += 12*Mth.sin(root.xRot);
                }
                case SHALE_MAW -> {
                    root.getChild("jaw").xRot += .32f*slash+.08f*breathe;
                    root.getChild("tail").yRot += .39f*Mth.sin(age*.13f);
                }
                default -> {}
            }
        }
    }
}
