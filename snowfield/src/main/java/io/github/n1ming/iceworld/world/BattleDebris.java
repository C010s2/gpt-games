package io.github.n1ming.iceworld.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Persistent terrain. The same footprint rules govern both placement and subsequent rituals. */
public enum BattleDebris {
    RIDGE(Blocks.PACKED_ICE, 10, 33, 3),
    MAGMA(Blocks.MAGMA_BLOCK, 6, 22, 1),
    PILLAR(Blocks.CHISELED_DEEPSLATE, 6, 22, 2),
    BRIAR(Blocks.SWEET_BERRY_BUSH, 6, 22, 1),
    WEB(Blocks.COBWEB, 6, 22, 1);

    private final Block material;
    private final int inner, outer, height;

    BattleDebris(Block material, int inner, int outer, int height) {
        this.material = material;
        this.inner = inner;
        this.outer = outer;
        this.height = height;
    }

    private boolean inField(int dx, int dz) {
        int distance = dx * dx + dz * dz;
        // Keep the boss's landing area and the approach from the southern altar free.
        return distance >= inner * inner && distance <= outer * outer
                && (dz <= 0 || Math.abs(dx) > (this == RIDGE ? 4 : 1));
    }

    private boolean matches(BlockState state) {
        return state.is(material) || this == BRIAR && state.getBlock() instanceof SweetBerryBushBlock;
    }

    /** Adjacent full blocks form a wall, not a piece of cover. Do not exempt player walls. */
    public boolean permits(ServerLevel level, BlockPos base, BlockPos pos, BlockState state) {
        int y = pos.getY() - base.getY();
        if (y < 0 || y >= height || !matches(state)
                || !inField(pos.getX() - base.getX(), pos.getZ() - base.getZ())) return false;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (matches(level.getBlockState(pos.relative(side)))) return false;
        }
        return true;
    }

    public boolean place(ServerLevel level, BlockPos base, Vec3 hit, int layers, Block rockBriar) {
        BlockPos pos = BlockPos.containing(hit.x, base.getY(), hit.z);
        if (!inField(pos.getX() - base.getX(), pos.getZ() - base.getZ())
                || !level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)
                || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) return false;
        // At most one column in each 4x4 area, even after repeated fights or a reload.
        // Also consider the upper half of a partly mined pillar.
        for (BlockPos cell : BlockPos.betweenClosed(pos.offset(-3, 0, -3), pos.offset(3, height - 1, 3))) {
            if (!level.hasChunkAt(cell) || matches(level.getBlockState(cell))) return false;
        }
        int count = Math.min(layers, height);
        AABB box = new AABB(pos).expandTowards(0, count - 1, 0).inflate(.16);
        if (!level.getEntities((Entity)null, box, e -> !e.isSpectator()).isEmpty()) return false;
        for (int n = 0; n < count; n++) {
            BlockPos p = pos.above(n);
            if (!level.isInWorldBounds(p)) return false;
            BlockState old = level.getBlockState(p);
            if (!old.isAir() && !(old.is(Blocks.SNOW) && old.getValue(SnowLayerBlock.LAYERS) == 1)) return false;
        }
        BlockState state = material.defaultBlockState();
        if (this == BRIAR) {
            if (!state.canSurvive(level, pos)) state = rockBriar.defaultBlockState();
            state = state.setValue(SweetBerryBushBlock.AGE, SweetBerryBushBlock.MAX_AGE);
        }
        for (int n = 0; n < count; n++) {
            if (!level.setBlockAndUpdate(pos.above(n), state)) break;
        }
        return true;
    }
}
