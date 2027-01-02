package io.github.n1ming.iceworld.wild;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import java.util.function.Supplier;

import java.util.Locale;

@net.neoforged.fml.common.EventBusSubscriber(modid = Wildlife.MOD, value = Dist.CLIENT, bus = net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class WildRenderer<T extends Mob> extends MobRenderer<T, WildRenderer.Rig<T>> {
    enum Shape {
        RIME_STAG(.55f, 0), AMBER_MARMOT(.32f, 0), LANTERN_OWL(.3f, 11),
        GLACIER_YAK(.8f, 0), SHARD_HOUND(.5f, 3), DRIFT_WRAITH(.4f, 10);

        final ModelLayerLocation layer;
        final ResourceLocation texture;
        final float shadow;
        final int light;

        Shape(float shadow, int light) {
            String id = name().toLowerCase(Locale.ROOT);
            this.layer = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Wildlife.MOD, id), "main");
            this.texture = ResourceLocation.fromNamespaceAndPath(Wildlife.MOD, "textures/entity/" + id + ".png");
            this.shadow = shadow;
            this.light = light;
        }
    }

    private final Shape shape;

    private WildRenderer(EntityRendererProvider.Context context, Shape shape) {
        super(context, new Rig<>(context.bakeLayer(shape.layer), shape), shape.shadow);
        this.shape = shape;
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (Shape shape : Shape.values()) {
            event.registerLayerDefinition(shape.layer, () -> WildMeshes.make(shape));
        }
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        bind(event, Wildlife.STAG, Shape.RIME_STAG);
        bind(event, Wildlife.MARMOT, Shape.AMBER_MARMOT);
        bind(event, Wildlife.OWL, Shape.LANTERN_OWL);
        bind(event, Wildlife.YAK, Shape.GLACIER_YAK);
        bind(event, Wildlife.HOUND, Shape.SHARD_HOUND);
        bind(event, Wildlife.WRAITH, Shape.DRIFT_WRAITH);
    }

    private static <T extends Mob> void bind(EntityRenderersEvent.RegisterRenderers event,
                                            Supplier<EntityType<T>> type, Shape shape) {
        event.registerEntityRenderer(type.get(), context -> new WildRenderer<>(context, shape));
    }

    @Override protected void scale(T mob, PoseStack stack, float partialTick) {
        if (mob.isBaby()) stack.scale(.5f, .5f, .5f);
    }

    @Override public ResourceLocation getTextureLocation(T mob) { return shape.texture; }

    @Override protected int getBlockLightLevel(T mob, BlockPos pos) {
        return Math.max(shape.light, super.getBlockLightLevel(mob, pos));
    }

    static final class Rig<T extends Mob> extends HierarchicalModel<T> {
        private final Shape shape;
        private final ModelPart root;
        private final ModelPart head;
        private final ModelPart[] limbs;
        private final ModelPart tail;

        Rig(ModelPart root, Shape shape) {
            this.root = root;
            this.shape = shape;
            this.head = root.getChild("head");
            boolean quadruped = shape != Shape.DRIFT_WRAITH && shape != Shape.LANTERN_OWL;
            this.limbs = new ModelPart[quadruped ? 4 : 2];
            for (int i = 0; i < limbs.length; i++) limbs[i] = root.getChild("limb" + i);
            this.tail = quadruped ? root.getChild("tail") : null;
        }

        @Override public ModelPart root() { return root; }

        @Override public void setupAnim(T mob, float step, float speed, float age, float yaw, float pitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            head.yRot = Mth.clamp(yaw, -60, 60) * Mth.DEG_TO_RAD;
            head.xRot = Mth.clamp(pitch, -35, 35) * Mth.DEG_TO_RAD;
            float idle = Mth.sin(age * .1f);
            if (shape == Shape.LANTERN_OWL) {
                float flap = mob.onGround() ? .09f + idle * .04f : 1.3f + .77f * Mth.sin(age * 1.2f);
                limbs[0].zRot = flap;
                limbs[1].zRot = -flap;
                head.zRot = .12f * Mth.sin(age * .12f);
            } else if (shape == Shape.DRIFT_WRAITH) {
                root.y = 1.3f * idle;
                for (int i = 0; i < 2; i++) {
                    limbs[i].xRot = -.45f + .22f * Mth.sin(age * .11f + i);
                    limbs[i].zRot = (i == 0 ? 1 : -1) * (.31f + .12f * idle);
                }
                root.getChild("heart").yRot = age * .055f;
            } else {
                float stride = shape == Shape.AMBER_MARMOT ? 1.1f : .67f;
                float swing = Mth.cos(step * stride) * speed * (shape == Shape.GLACIER_YAK ? .75f : 1.08f);
                limbs[0].xRot = limbs[3].xRot = swing;
                limbs[1].xRot = limbs[2].xRot = -swing;
                tail.yRot = .23f * Mth.sin(age * .18f) + swing * .25f;
                head.xRot += .04f * idle + .05f * Math.abs(swing);
                if (shape == Shape.SHARD_HOUND || shape == Shape.GLACIER_YAK) {
                    head.xRot -= Mth.sin(attackTime * Mth.PI) * .55f;
                }
            }
        }
    }
}
