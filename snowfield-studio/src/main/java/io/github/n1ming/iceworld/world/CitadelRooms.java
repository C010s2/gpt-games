package io.github.n1ming.iceworld.world;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.fml.ModList;
import net.minecraft.core.registries.BuiltInRegistries;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;

/** Uses the same local coordinates checked against the baked plans by tools/palaces.py. */
public final class CitadelRooms {
    private CitadelRooms() {}

    private record Rooms(int[][] chests, int[][] guards, Vault[] vaults) {}
    private record Vault(int[] door, String wall, String rune, int[][] switches) {}

    // Lazy holder permits registration before the registry freeze.
    private static final class Plans {
        private static final Map<String,Rooms> ALL = load();
        private static Map<String,Rooms> load() {
            var file = ModList.get().getModFileById(IceWorld.ID).getFile()
                    .findResource("data","ice_world","palaces","rooms.json");
            try (var reader=Files.newBufferedReader(file)) {
                return new Gson().fromJson(reader,new TypeToken<Map<String,Rooms>>() {}.getType());
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read Snowfield citadel rooms",e);
            }
        }
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(CitadelRooms::pressRune);
    }

    private static BlockPos offset(BlockPos origin, int[] xyz) {
        return origin.offset(xyz[0],xyz[1],xyz[2]);
    }

    public static void populate(WorldGenLevel level, BoundingBox clip, BlockPos origin,
                                String style, RandomSource random) {
        Rooms rooms = Plans.ALL.get(style);
        if (rooms==null) return;
        for (var xyz : rooms.chests) {
            BlockPos pos = offset(origin,xyz);
            if (!clip.isInside(pos)) continue;
            level.setBlock(pos,Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING,Direction.SOUTH),2);
            net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(level,random,pos,net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,IceWorld.id("chests/"+style)));
        }
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(IceWorld.id(Ritual.Court.byName(style).guard));
        if (type==null) return;
        for (var xyz : rooms.guards) {
            BlockPos pos = offset(origin,xyz);
            if (!clip.isInside(pos) || !(type.create(level.getLevel()) instanceof Mob mob)) continue;
            mob.moveTo(pos.getX()+.5,pos.getY()+.08,pos.getZ()+.5,0,0);
            mob.setPersistenceRequired();
            mob.restrictTo(pos,9);
            level.addFreshEntity(mob);
        }
    }

    private static void pressRune(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand()!=InteractionHand.MAIN_HAND || !(event.getLevel() instanceof ServerLevel world)
                || event.getEntity().isSpectator() || !event.getEntity().mayBuild()) return;
        BlockPos hit=event.getPos();
        var state=world.getBlockState(hit);
        if (!state.is(SnowWorld.INSCRIBED_FROST_BRICKS.get()) && !state.is(Blocks.CHISELED_QUARTZ_BLOCK)
                && !state.is(Blocks.AMETHYST_BLOCK)) return;
        for (var entry : Plans.ALL.entrySet()) {
            Vault[] vaults=entry.getValue().vaults;
            if (!state.is(block(vaults[0].rune))) continue;
            BlockPos origin=Palace.at(world,hit,entry.getKey());
            if (origin==null) return;
            for (Vault vault : vaults) {
                for (int i=0;i<vault.switches.length;i++) {
                    if (!offset(origin,vault.switches[i]).equals(hit)) continue;
                    if (unlock(world,origin,vault,i,hit)) {
                        event.setCancellationResult(InteractionResult.SUCCESS);
                        event.setCanceled(true);
                    }
                    return;
                }
            }
        }
    }

    private static Block block(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
    }

    /** The number of bright stones above each key gives its place in the chord.
     * Lit keys are their own persistent state, including across chunk reloads. */
    private static boolean unlock(ServerLevel world, BlockPos origin, Vault vault, int index, BlockPos hit) {
        BlockPos door=offset(origin,vault.door);
        Block face=block(vault.wall);
        Block lit=SnowWorld.DAWN_LANTERN.get();
        Block rune=block(vault.rune);
        for (var pos : BlockPos.betweenClosed(door.west(),door.east().above(2))) {
            if (!world.getChunkSource().hasChunk(pos.getX()>>4,pos.getZ()>>4)
                    || !world.getBlockState(pos).is(face)) return false;
        }
        boolean inOrder=true;
        for (int i=0;i<vault.switches.length;i++) {
            var pos=offset(origin,vault.switches[i]);
            if (!world.getChunkSource().hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
            var state=world.getBlockState(pos);
            if (!state.is(lit) && !state.is(rune)) return false;
            if (state.is(lit)!=(i<index)) inOrder=false;
        }
        if (!inOrder) {
            for (var xyz : vault.switches) {
                var pos=offset(origin,xyz);
                if (world.getBlockState(pos).is(lit)) world.setBlockAndUpdate(pos,rune.defaultBlockState());
            }
            world.playSound(null,hit,SoundEvents.ANVIL_LAND,SoundSource.BLOCKS,.35f,.65f);
            world.sendParticles(ParticleTypes.SMOKE,hit.getX()+.5,hit.getY()+.5,hit.getZ()+1.1,12,.2,.2,.1,.02);
            return true;
        }
        world.setBlockAndUpdate(hit,lit.defaultBlockState());
        world.playSound(null,hit,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,1.5f,.7f+.32f*index);
        world.sendParticles(ParticleTypes.END_ROD,hit.getX()+.5,hit.getY()+.5,hit.getZ()+1.1,15,.2,.2,.1,.05);
        if (index+1==vault.switches.length) {
            for (var pos : BlockPos.betweenClosed(door.west(),door.east().above(2))) {
                world.removeBlock(pos.immutable(),false);
            }
            world.playSound(null,door,SoundEvents.PISTON_CONTRACT,SoundSource.BLOCKS,1.3f,.55f);
            world.sendParticles(ParticleTypes.SNOWFLAKE,door.getX()+.5,door.getY()+1.5,door.getZ()+.5,
                    100,1,1,.4,.08);
        }
        return true;
    }
}
