package io.github.n1ming.iceworld.world;

import io.github.n1ming.iceworld.flora.Flora;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class SnowWorld {
    private static final String MOD = "ice_world";
    public static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, id("snowfield"));
    static final ResourceKey<Biome> GROVE = ResourceKey.create(Registries.BIOME, id("rime_grove"));
    static final ResourceKey<Biome> VALLEY = ResourceKey.create(Registries.BIOME, id("prism_valley"));
    private static final DeferredRegister<Block> BLOCK_REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD);
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, MOD);
    public static final List<RegistryObject<Block>> BLOCKS = new ArrayList<>();

    public static final RegistryObject<Block> WINDPACK = block("windpack", Blocks.SNOW_BLOCK);
    public static final RegistryObject<Block> PERMAFROST = block("permafrost", Blocks.DIRT);
    public static final RegistryObject<Block> FROSTSTONE = block("froststone", Blocks.STONE);
    public static final RegistryObject<Block> FROST_BRICKS = block("frost_bricks", Blocks.STONE_BRICKS);
    public static final RegistryObject<Block> CRACKED_FROST_BRICKS = block("cracked_frost_bricks", Blocks.CRACKED_STONE_BRICKS);
    public static final RegistryObject<Block> INSCRIBED_FROST_BRICKS = lit("inscribed_frost_bricks", Blocks.STONE_BRICKS, 5);
    public static final RegistryObject<Block> RUNE_PILLAR = register("rune_pillar", () ->
            new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.QUARTZ_PILLAR)));
    public static final RegistryObject<Block> NIGHT_MARBLE = block("night_marble", Blocks.DEEPSLATE);
    public static final RegistryObject<Block> NIGHT_BRICKS = block("night_bricks", Blocks.DEEPSLATE_BRICKS);
    public static final RegistryObject<Block> STAR_TILE = lit("star_tile", Blocks.DEEPSLATE_TILES, 4);
    public static final RegistryObject<Block> GLACIER_ICE = block("glacier_ice", Blocks.PACKED_ICE);
    public static final RegistryObject<Block> TWILIGHT_ICE = lit("twilight_ice", Blocks.BLUE_ICE, 4);
    public static final RegistryObject<Block> STAR_ICE_ORE = lit("star_ice_ore", Blocks.IRON_ORE, 5);
    public static final RegistryObject<Block> STAR_ICE = lit("star_ice", Blocks.AMETHYST_BLOCK, 9);
    public static final RegistryObject<Block> DAWN_LANTERN = lit("dawn_lantern", Blocks.SEA_LANTERN, 15);
    public static final RegistryObject<Block> AURORA_GLASS = register("aurora_glass", () ->
            new GlassBlock(BlockBehaviour.Properties.copy(Blocks.GLASS).lightLevel(s -> 6)));
    public static final RegistryObject<Block> RIME_LOG = register("rime_log", Flora::rimeLog);
    public static final RegistryObject<Block> RIME_PLANKS = block("rime_planks", Blocks.SPRUCE_PLANKS);
    public static final RegistryObject<Block> RIME_LEAVES = register("rime_leaves", () ->
            new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.SPRUCE_LEAVES)));
    public static final RegistryObject<Block> RIME_SAPLING = register("rime_sapling", RimeSapling::new);
    public static final RegistryObject<Block> AURORA_BLOOM = register("aurora_bloom", () -> new SnowPlant(10, 13));
    public static final RegistryObject<Block> HOARFROST_FERN = register("hoarfrost_fern", () -> new SnowPlant(0, 10));

    private SnowWorld() {}

    private static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(MOD, name);
    }

    private static RegistryObject<Block> register(String name, Supplier<Block> block) {
        RegistryObject<Block> value = BLOCK_REGISTRY.register(name, block);
        BLOCKS.add(value);
        ITEMS.register(name, () -> new BlockItem(value.get(), new Item.Properties()));
        return value;
    }

    private static RegistryObject<Block> block(String name, Block template) {
        return register(name, () -> new Block(BlockBehaviour.Properties.copy(template)));
    }

    private static RegistryObject<Block> lit(String name, Block template, int light) {
        return register(name, () -> new Block(BlockBehaviour.Properties.copy(template).lightLevel(s -> light)));
    }

    public static void register(IEventBus bus) {
        BLOCK_REGISTRY.register(bus);
        ITEMS.register(bus);
        FEATURES.register("snowfield_landmarks", SnowfieldFeature::new);
        FEATURES.register(bus);
        MinecraftForge.EVENT_BUS.addListener(SnowWorld::keepSnowing);
    }

    private static void keepSnowing(TickEvent.LevelTickEvent event) {
        // Vanilla dimensions share server weather timers. Only change this Level's interpolation
        // values on the two logical sides, so /weather and sleep still work in the Overworld.
        if (event.phase == TickEvent.Phase.END && event.level.dimension().equals(KEY)) {
            event.level.setRainLevel(1F);
            if(event.level instanceof ServerLevel world){
                world.setThunderLevel(0F);
                WinterThrone.get(world).broadcast(world);
            }
        }
    }

    public static class SnowPlant extends BushBlock {
        private final VoxelShape shape;

        SnowPlant(int light, int height) {
            this(light, height, false);
        }

        protected SnowPlant(int light, int height, boolean grows) {
            super((grows ? BlockBehaviour.Properties.of().randomTicks() : BlockBehaviour.Properties.of())
                    .noCollission().instabreak().sound(SoundType.GRASS).lightLevel(s -> light));
            shape = Block.box(2, 0, 2, 14, height, 14);
        }

        @Override
        protected boolean mayPlaceOn(BlockState ground, BlockGetter world, BlockPos pos) {
            return ground.is(WINDPACK.get()) || ground.is(PERMAFROST.get()) || ground.is(Blocks.SNOW_BLOCK)
                    || ground.is(FROSTSTONE.get()) || super.mayPlaceOn(ground, world, pos);
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
            return shape;
        }
    }

    private static final class RimeSapling extends SnowPlant implements BonemealableBlock {
        RimeSapling() {
            super(0, 14, true);
        }

        @Override
        public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
            if (world.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextInt(7) == 0
                    && world.isAreaLoaded(pos, 4)) {
                SnowfieldFeature.growPine(world, pos, random);
            }
        }

        @Override
        public boolean isValidBonemealTarget(LevelReader world, BlockPos pos, BlockState state, boolean client) {
            return true;
        }

        @Override
        public boolean isBonemealSuccess(Level world, RandomSource random, BlockPos pos, BlockState state) {
            return random.nextFloat() < 0.65F;
        }

        @Override
        public void performBonemeal(ServerLevel world, RandomSource random, BlockPos pos, BlockState state) {
            if (world.isAreaLoaded(pos, 4)) SnowfieldFeature.growPine(world, pos, random);
        }
    }
}
