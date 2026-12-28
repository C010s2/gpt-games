package io.github.n1ming.iceworld.world;

import io.github.n1ming.iceworld.flora.Flora;
import io.github.n1ming.iceworld.labyrinth.Labyrinth;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import static io.github.n1ming.iceworld.world.SnowWorld.*;

/** Runs once in each decorated snowfield chunk, before the vanilla snow-and-freeze pass. */
final class SnowfieldFeature extends Feature<NoneFeatureConfiguration> {
    SnowfieldFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel world = context.level();
        // Keep groves, shrines and large ice spikes out of palace courts and entrances.
        if (world.getChunk(context.origin()).getAllReferences().keySet().stream()
                .anyMatch(s -> s instanceof Palace || s instanceof Labyrinth)) return false;
        RandomSource random = context.random();
        BlockPos center = surface(world, context.origin().getX() + 8, context.origin().getZ() + 8);
        var biome = world.getBiome(center);
        boolean grove = biome.is(GROVE);
        boolean valley = biome.is(VALLEY);
        if (random.nextInt(35) == 0 && shrine(world, center, random)) return true;

        int pines = grove ? 3 + random.nextInt(5) : random.nextInt(valley ? 14 : 5) == 0 ? 1 : 0;
        int spires = valley ? 1 + random.nextInt(3) : random.nextInt(grove ? 15 : 9) == 0 ? 1 : 0;
        boolean changed = false;
        for (int i = 0; i < spires; i++) {
            BlockPos base = nearby(world, center, random, 7);
            if (land(world, base)) {
                cluster(world, base, random);
                changed = true;
            }
        }
        for (int i = 0; i < pines; i++) {
            BlockPos base = nearby(world, center, random, 7);
            if (land(world, base)) changed |= growPine(world, base, random);
        }
        // Flowers grow in little drifts, with larger gaps between them on the open steppe.
        if (random.nextInt(3) != 0) {
            BlockPos patch = nearby(world, center, random, 7);
            int count = 3 + random.nextInt(8);
            for (int i = 0; i < count; i++) {
                BlockPos base = nearby(world, patch, random, 3);
                if (!land(world, base)) continue;
                BlockState plant = random.nextInt(12) == 0 ? Flora.matureFrostroot()
                        : (random.nextInt(4) == 0 ? AURORA_BLOOM : HOARFROST_FERN).get().defaultBlockState();
                if (plant.canSurvive(world, base)) {
                    world.setBlock(base, plant, Block.UPDATE_CLIENTS);
                    changed = true;
                }
            }
        }
        return changed;
    }

    private static BlockPos surface(WorldGenLevel world, int x, int z) {
        return new BlockPos(x, world.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), z);
    }

    private static BlockPos nearby(WorldGenLevel world, BlockPos center, RandomSource random, int radius) {
        return surface(world, center.getX() + random.nextInt(2 * radius + 1) - radius,
                center.getZ() + random.nextInt(2 * radius + 1) - radius);
    }

    private static boolean land(WorldGenLevel world, BlockPos base) {
        if (base.getY() < world.getSeaLevel() || base.getY() + 28 >= world.getMaxBuildHeight()) return false;
        BlockState floor = world.getBlockState(base.below());
        return floor.is(WINDPACK.get()) || floor.is(PERMAFROST.get()) || floor.is(Blocks.SNOW_BLOCK)
                || floor.is(FROSTSTONE.get());
    }

    private static void put(LevelAccessor world, BlockPos pos, Block block) {
        world.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS);
    }

    static boolean growPine(LevelAccessor world, BlockPos base, RandomSource random) {
        int height = random.nextInt(5) == 0 ? 12 + random.nextInt(5) : 6 + random.nextInt(5);
        if (base.getY() + height >= world.getMaxBuildHeight()) return false;
        for (int i = 0; i <= height; i++) {
            BlockState block = world.getBlockState(base.above(i));
            if (!block.isAir() && !block.is(RIME_SAPLING.get()) && !block.is(Blocks.SNOW)) return false;
        }
        for (int i = 0; i < height; i++) put(world, base.above(i), RIME_LOG.get());
        // Layered boughs with uneven edges. Distance is set for natural decay after logging.
        for (int down = 0; down <= height - 2; down++) {
            int radius = down == 0 ? 0 : Math.min(4, 1 + down / 4 + (down % 3 == 0 ? 1 : 0));
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int distance = Math.abs(dx) + Math.abs(dz);
                    if (distance > radius + (radius > 1 ? 1 : 0)) continue;
                    if (distance > radius && random.nextBoolean()) continue;
                    BlockPos pos = base.offset(dx, height - down, dz);
                    BlockState block = world.getBlockState(pos);
                    if (!block.isAir() && !block.is(Blocks.SNOW)) continue;
                    world.setBlock(pos, RIME_LEAVES.get().defaultBlockState()
                            .setValue(LeavesBlock.DISTANCE, Math.max(1, distance)), Block.UPDATE_CLIENTS);
                }
            }
        }
        return true;
    }

    private static void cluster(WorldGenLevel world, BlockPos base, RandomSource random) {
        int height = 6 + random.nextInt(14);
        int direction = random.nextBoolean() ? 1 : -1;
        boolean alongX = random.nextBoolean();
        for (int shaft = -1; shaft <= 1; shaft++) {
            int h = shaft == 0 ? height : 2 + random.nextInt(height / 2);
            int radius = shaft == 0 ? 2 : 1;
            int offset = shaft * (2 + random.nextInt(2));
            for (int y = -3; y < h; y++) {
                int side = Math.max(0, y) / 6 * direction;
                int width = y < h / 3 ? radius : y < h - 2 ? 1 : 0;
                BlockPos layer = base.offset(alongX ? side : offset, y, alongX ? offset : side);
                for (int x = -width; x <= width; x++) {
                    for (int z = -width; z <= width; z++) {
                        if (Math.abs(x) + Math.abs(z) > width) continue;
                        BlockPos pos = layer.offset(x, 0, z);
                        BlockState state = world.getBlockState(pos);
                        if (!state.isAir() && !state.is(WINDPACK.get()) && !state.is(Blocks.SNOW_BLOCK)
                                && !state.is(PERMAFROST.get())) continue;
                        Block block = y < h / 3 || x + z < 0 ? TWILIGHT_ICE.get() : GLACIER_ICE.get();
                        if (y == h - 1 && shaft == 0) block = STAR_ICE.get();
                        else if (y >= 0 && y < 3 && random.nextInt(18) == 0) block = STAR_ICE_ORE.get();
                        put(world, pos, block);
                    }
                }
            }
        }
    }

    private static final int[][] PILLARS = {
            {-5,-2}, {-5,2}, {5,-2}, {5,2}, {-2,-5}, {2,-5}, {-2,5}, {2,5}
    };

    private static boolean shrine(WorldGenLevel world, BlockPos center, RandomSource random) {
        if (!land(world, center)) return false;
        // Reject cliffs, water and previously decorated ground before writing any masonry.
        int floorY = center.getY();
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                if (Math.abs(x) + Math.abs(z) > 7) continue;
                BlockPos p = surface(world, center.getX() + x, center.getZ() + z);
                if (!land(world, p) || Math.abs(p.getY() - center.getY()) > 2) return false;
                floorY = Math.max(floorY, p.getY() - 1);
            }
        }
        BlockPos floor = center.atY(floorY);
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                int axis = Math.max(Math.abs(x), Math.abs(z));
                int diagonal = Math.abs(x) + Math.abs(z);
                if (diagonal > 7) continue;
                BlockPos tile = floor.offset(x, 0, z);
                for (int d = 1; d <= 4 && world.isEmptyBlock(tile.below(d)); d++) {
                    put(world, tile.below(d), NIGHT_MARBLE.get());
                }
                Block stone = random.nextInt(5) == 0 ? CRACKED_FROST_BRICKS.get() : FROST_BRICKS.get();
                if (axis == 5 || diagonal == 7) stone = NIGHT_BRICKS.get();
                if (diagonal == 3 || (axis < 3 && (x == 0 || z == 0))) stone = STAR_TILE.get();
                put(world, tile, stone);
            }
        }
        int brokenSide = random.nextInt(4);
        for (int i = 0; i < PILLARS.length; i++) {
            BlockPos root = floor.offset(PILLARS[i][0], 0, PILLARS[i][1]);
            int height = i / 2 == brokenSide ? 1 + random.nextInt(3) : 5;
            put(world, root.above(), INSCRIBED_FROST_BRICKS.get());
            for (int y = 2; y <= height; y++) put(world, root.above(y), RUNE_PILLAR.get());
            if (height == 5) {
                put(world, root.above(6), DAWN_LANTERN.get());
                put(world, root.above(7), NIGHT_BRICKS.get());
                if (i % 2 == 0) {
                    for (int d = 1; d <= 3; d++) {
                        BlockPos arch = root.offset(i >= 4 ? d : 0, 6, i < 4 ? d : 0);
                        put(world, arch, d == 2 ? INSCRIBED_FROST_BRICKS.get() : FROST_BRICKS.get());
                        put(world, arch.above(), NIGHT_BRICKS.get());
                    }
                }
            }
        }
        put(world, floor.above(), STAR_TILE.get());
        put(world, floor.above(2), STAR_ICE.get());
        return true;
    }
}
