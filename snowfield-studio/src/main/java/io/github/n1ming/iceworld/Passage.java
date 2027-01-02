package io.github.n1ming.iceworld;

import io.github.n1ming.iceworld.world.SnowWorld;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.List;

final class Passage extends Item {
    private static final String RETURN = "ice_world:origin";
    Passage() { super(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON)); }

    static BlockPos surface(ServerLevel world, BlockPos center) {
        if (!world.getWorldBorder().isWithinBounds(center)) return null;
        // Level.getHeight can return the build floor when this dimension has no nearby player.
        int x = center.getX(), z = center.getZ();
        var chunk = world.getChunk(x >> 4, z >> 4);
        BlockPos pos = new BlockPos(x, chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x & 15, z & 15) + 1, z);
        if (world.getBlockState(pos.below()).is(Blocks.SNOW)) pos = pos.below();
        var floor = world.getBlockState(pos.below());
        if (floor.is(BlockTags.LOGS) || floor.is(SnowWorld.RIME_LOG.get())
                || floor.is(SnowWorld.STAR_ICE.get()) || floor.is(SnowWorld.TWILIGHT_ICE.get())) return null;
        return safe(world,pos) ? pos : null;
    }

    static boolean safe(ServerLevel world, BlockPos pos) {
        if (!world.getWorldBorder().isWithinBounds(pos) || world.isOutsideBuildHeight(pos.above())) return false;
        var floor = world.getBlockState(pos.below());
        if (!floor.isFaceSturdy(world,pos.below(),Direction.UP) || !floor.getFluidState().isEmpty()
                || floor.is(Blocks.MAGMA_BLOCK) || floor.is(Blocks.CACTUS) || floor.is(Blocks.CAMPFIRE)) return false;
        for (BlockPos b : new BlockPos[]{pos,pos.above()}) {
            var block = world.getBlockState(b);
            if (!block.getFluidState().isEmpty() || block.is(BlockTags.FIRE) || block.is(Blocks.POWDER_SNOW)
                    || block.is(Blocks.SWEET_BERRY_BUSH) || block.is(Blocks.WITHER_ROSE)) return false;
        }
        double minimumY = world.getBlockState(pos).is(Blocks.RED_CARPET) ? .065 : .01;
        return world.noCollision(new AABB(pos.getX()+.18,pos.getY()+minimumY,pos.getZ()+.18,
                pos.getX()+.82,pos.getY()+1.9,pos.getZ()+.82));
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer server)) return InteractionResultHolder.success(stack);
        boolean entering = level.dimension().equals(Level.OVERWORLD);
        if (!entering && !level.dimension().equals(SnowWorld.KEY)) return Gear.error(player,stack,"passage");
        ServerLevel target = server.server.getLevel(entering ? SnowWorld.KEY : Level.OVERWORLD);
        if (target == null || player.isPassenger() || player.isSleeping()) return Gear.error(player,stack,"blocked");
        CompoundTag travel = server.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        BlockPos origin = entering ? server.blockPosition() : travel.contains(RETURN)
                ? BlockPos.of(travel.getLong(RETURN)) : target.getSharedSpawnPos();
        BlockPos landing = !entering && safe(target,origin) ? origin : null;
        if (landing == null) {
            for (BlockPos candidate : BlockPos.spiralAround(origin,14,Direction.EAST,Direction.SOUTH)) {
                landing = surface(target,candidate);
                if (landing != null) break;
            }
        }
        if (landing == null) return Gear.error(player,stack,"unsafe");
        Vec3 to = Vec3.atBottomCenterOf(landing);
        server.teleportTo(target,to.x,to.y+.05,to.z,server.getYRot(),server.getXRot());
        if (server.level()!=target) return Gear.error(player,stack,"blocked");
        if (entering) travel.putLong(RETURN,origin.asLong());
        else travel.remove(RETURN);
        server.getPersistentData().put(Player.PERSISTED_NBT_TAG,travel);
        server.setDeltaMovement(Vec3.ZERO);
        server.fallDistance=0;
        server.getCooldowns().addCooldown(this,60);
        target.playSound(null,landing,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,2,.67f);
        target.sendParticles(ParticleTypes.END_ROD,to.x,to.y+1,to.z,40,.47,.88,.47,.035);
        server.displayClientMessage(Component.translatable(entering ? "msg.ice_world.enter" : "msg.ice_world.home")
                .withStyle(ChatFormatting.AQUA),true);
        return InteractionResultHolder.consume(stack);
    }

    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext level, List<Component> lines, TooltipFlag flag) { Gear.hint(this,lines); }
}

