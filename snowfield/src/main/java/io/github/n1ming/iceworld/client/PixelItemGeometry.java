package io.github.n1ming.iceworld.client;

import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.IModelBuilder;
import net.minecraftforge.client.model.QuadTransformers;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.SimpleUnbakedGeometry;
import net.minecraftforge.client.model.geometry.UnbakedGeometryHelper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.Map;
import java.util.function.Function;

/**
 * A single-layer item with the vanilla display transforms, depth and overrides.
 * The front of a generated item is normally a cutout across the whole square.
 * UV shrinking can move its alpha edge away from the geometric rim. Here all
 * outer edges belong to the mesh and no face straddles a transparent texel.
 */
@Mod.EventBusSubscriber(modid = IceWorld.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PixelItemGeometry extends SimpleUnbakedGeometry<PixelItemGeometry> {
    @SubscribeEvent
    public static void register(ModelEvent.RegisterGeometryLoaders event) {
        IGeometryLoader<PixelItemGeometry> loader = (json, context) -> new PixelItemGeometry(json);
        event.register("pixel_item", loader);
    }

    private final byte[] detail = new byte[16 * 16];

    private PixelItemGeometry(com.google.gson.JsonObject json) {
        if (!json.has("inlay")) return;
        for (var pixel : json.getAsJsonArray("inlay")) {
            var entry = pixel.getAsJsonArray();
            int x = entry.get(0).getAsInt(), y = entry.get(1).getAsInt();
            if (x >= 0 && x < 16 && y >= 0 && y < 16) detail[x + y * 16] = entry.get(2).getAsByte();
        }
    }

    @Override
    protected void addQuads(IGeometryBakingContext context, IModelBuilder<?> builder, ModelBaker baker,
                            Function<Material, TextureAtlasSprite> sprites, ModelState state, ResourceLocation location) {
        TextureAtlasSprite sprite = sprites.apply(context.getMaterial("layer0"));
        SpriteContents image = sprite.contents();
        // Packs can replace the art with high-resolution or animated textures.
        // Let the game's generator handle those, without applying our 16px ornament map.
        if (image.width() != 16 || image.height() != 16 || image.getUniqueFrames().limit(2).count() > 1) {
            for (BlockElement element : UnbakedGeometryHelper.createUnbakedItemElements(0, image)) {
                element.faces.forEach((dir, face) -> builder.addUnculledFace(
                        UnbakedGeometryHelper.bakeElementFace(element, face, sprite, dir, state, location)));
            }
            return;
        }
        new Rim(sprite, builder, state, location, detail).build();
    }

    private record Rim(TextureAtlasSprite sprite, IModelBuilder<?> builder, ModelState state,
                       ResourceLocation location, byte[] detail) {
        private static final Direction[] SIDES = { Direction.WEST, Direction.EAST, Direction.UP, Direction.DOWN };

        // 0 = open air, 1 = body, 2 = raised metal, 3 = raised luminous crystal.
        int depth(int x, int y) {
            if (x < 0 || x >= 16 || y < 0 || y >= 16 || sprite.contents().isTransparent(0, x, y)) return 0;
            return Math.max(1, detail[x + y * 16]);
        }

        void build() {
            for (int y = 0; y < 16; ++y) {
                for (int x = 0; x < 16; ++x) {
                    int d = depth(x, y);
                    if (d == 0) continue;
                    boolean lit = d == 3;
                    float half = d > 1 ? .8125f : .5f;
                    face(Direction.NORTH, x, y, 8 - half, 8 + half, lit);
                    face(Direction.SOUTH, x, y, 8 - half, 8 + half, lit);
                    for (Direction side : SIDES) {
                        int neighbor = depth(x + side.getStepX(), y - side.getStepY());
                        if (neighbor == 0) face(side, x, y, 7.5f, 8.5f, lit);
                        if (d > 1 && neighbor <= 1) {
                            face(side, x, y, 8 - half, 7.5f, lit);
                            face(side, x, y, 8.5f, 8 + half, lit);
                        }
                    }
                }
            }
        }

        // Every edge meets a matching segment, including the inner rim of a curved
        // blade. UV coordinates stay within one texel, away from transparent neighbors.
        void face(Direction dir, int x, int y, float z0, float z1, boolean lit) {
            var uv = new BlockFaceUV(new float[]{x+.25f, y+.25f, x+.75f, y+.75f}, 0);
            var face = new BlockElementFace(null, 0, "#layer0", uv);
            var element = new BlockElement(new Vector3f(x, 15 - y, z0), new Vector3f(x+1, 16 - y, z1),
                    Map.of(dir, face), null, !lit);
            var quad = UnbakedGeometryHelper.bakeElementFace(element, face, sprite, dir, state, location);
            if (lit) QuadTransformers.settingMaxEmissivity().processInPlace(quad);
            builder.addUnculledFace(quad);
        }
    }
}
