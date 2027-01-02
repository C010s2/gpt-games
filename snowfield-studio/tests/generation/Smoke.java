package local.esmcptest;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.nio.file.*;
import io.github.n1ming.iceworld.boss.*;
import io.github.n1ming.iceworld.client.PhotonTimeline;
import com.lowdragmc.entitystudio.runtime.entity.*;
import com.lowdragmc.entitystudio.runtime.prefab.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Screenshot;


@Mod("esmcp_test")
public class Smoke {
    int frame=0;
    SnowGoddess queen;
    private static void log(String msg){
        com.mojang.logging.LogUtils.getLogger().info("SNOW_TEST "+msg);
    }
    boolean opened=false, stopped=false, ready=false;
    long start = System.nanoTime();
    public Smoke(){ NeoForge.EVENT_BUS.addListener(this::tick); }
    void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if(stopped) return;
        if(Files.exists(Path.of("stop-test")) || System.nanoTime()-start>165_000_000_000L) {
            stopped=true;
            mc.stop();
            return;
        }
        if(!opened && mc.screen instanceof TitleScreen && mc.getOverlay()==null) {
            opened=true;
            var settings = new LevelSettings("MCP-Sandbox",GameType.CREATIVE,false,Difficulty.NORMAL,true,
                new GameRules(), WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel("mcp-smoke-"+System.currentTimeMillis(),settings,
                new WorldOptions(42L,true,false),WorldPresets::createNormalWorldDimensions,mc.screen);
        }
        if(opened && !ready && mc.player!=null && mc.screen==null) {
            ready=true;
            mc.mouseHandler.releaseMouse();
            log("SNOW_TEST overworld ready");
            var server=mc.getSingleplayerServer();
            server.execute(()->{
                var key=net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,net.minecraft.resources.ResourceLocation.parse("ice_world:snowfield"));
                var level=java.util.Objects.requireNonNull(server.getLevel(key));
                var player=server.getPlayerList().getPlayers().getFirst();
                var y=level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,0,0);
                y=160;
                for(int x=-18;x<=18;x++)for(int z=-8;z<=25;z++)level.setBlockAndUpdate(new net.minecraft.core.BlockPos(x,y,z),net.minecraft.world.level.block.Blocks.SNOW_BLOCK.defaultBlockState());
                player.teleportTo(level,0.5,y+1,0.5,0,3);
                level.setDayTime(5400);
                var furnace=BuiltInRegistries.BLOCK.get(ResourceLocation.parse("ice_world:thawing_furnace"));
                var position=new net.minecraft.core.BlockPos(2,161,2);
                level.setBlockAndUpdate(position,furnace.defaultBlockState());
                var oven=(net.minecraft.world.Container)level.getBlockEntity(position);
                oven.setItem(0,new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("ice_world:frozen_alpaca"))));
                oven.setItem(1,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COAL));
                log("Cooking "+oven.getItem(0));
                int mobCount=0;
                for(var type:BuiltInRegistries.ENTITY_TYPE){
                    var id=BuiltInRegistries.ENTITY_TYPE.getKey(type);
                    if(!id.getNamespace().equals("ice_world"))continue;
                    var ent=type.create(level);
                    if(ent==null)throw new IllegalStateException(id.toString());
                    if(ent instanceof net.minecraft.world.entity.LivingEntity)mobCount++;
                    ent.discard();
                }
                log("Registered living types: "+mobCount);
            });
        }
        if(!ready||mc.level==null||mc.player==null||!mc.level.dimension().location().getNamespace().equals("ice_world"))return;
        frame++;
        if(frame==122){
            var server=mc.getSingleplayerServer();
            server.execute(()->{
                try{
                    var level=server.getPlayerList().getPlayers().getFirst().serverLevel();
                    var oven=(net.minecraft.world.Container)level.getBlockEntity(new net.minecraft.core.BlockPos(2,161,2));
                    log("Thawed -> "+BuiltInRegistries.ITEM.getKey(oven.getItem(2).getItem()));
                    for(String path:new String[]{"golden_court","tusk_keep","sky_sanctum","prism_nest","cinder_bastion","bell_abbey","thorn_manor"}){
                        var key=net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE,ResourceLocation.parse("ice_world:"+path));
                        var holder=level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getHolderOrThrow(key);
                        var nearest=level.getChunkSource().getGenerator().findNearestMapStructure(level,net.minecraft.core.HolderSet.direct(holder),net.minecraft.core.BlockPos.ZERO,12,false);
                        if(nearest==null)throw new IllegalStateException("Missing: "+path);
                        var chunk=new ChunkPos(nearest.getFirst());
                        var center=level.getChunk(chunk.x,chunk.z);
                        var start=center.getStartForStructure(holder.value());
                        log("Structure "+path+" "+chunk+" pieces "+start.getPieces().size()+" bounds "+start.getBoundingBox());
                        var pos=chunk.getMiddleBlockPosition(0);
                        int custom=0;
                        for(int y=-64;y<320;y++)if(BuiltInRegistries.BLOCK.getKey(center.getBlockState(pos.atY(y)).getBlock()).getNamespace().equals("ice_world"))custom++;
                        log("Center column "+path+" "+custom);
                    }
                    log("Done");
                }catch(Throwable ex){com.mojang.logging.LogUtils.getLogger().error("SNOW_TEST EXCEPTION",ex);}
                finally{mc.execute(()->{stopped=true;mc.stop();});}
            });
        }
    }
}
