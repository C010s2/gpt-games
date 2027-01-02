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
                int index=0;
                for(var name:new String[]{"snow_goddess","ice_emperor","frost_troll","cinder_wyrm","bell_warden","thorn_matron","prism_weaver"}){
                  var type=BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("ice_world:"+name));
                  var mob=(IceBoss)type.create(level);
                  if(mob instanceof SnowGoddess god){queen=god;mob.getPersistentData().putLong("ice_world:seal",new net.minecraft.core.BlockPos(0,y,4).asLong());}
                  int x=new int[]{0,-5,13,-11,1,6,-5}[index];
                  int z=new int[]{4,7,19,14,22,9,21}[index++];
                  mob.moveTo(.5+x,y+1,.5+z,180,0);
                  mob.setYBodyRot(180);mob.setYHeadRot(180);mob.setNoAi(true);mob.setPersistenceRequired();mob.setNoGravity(true);
                  level.addFreshEntity(mob);
                  if(mob==queen){
                    var throne=io.github.n1ming.iceworld.world.WinterThrone.get(level);
                    try{
                      var claim=throne.getClass().getDeclaredMethod("claim",java.util.UUID.class,net.minecraft.core.BlockPos.class);
                      claim.setAccessible(true);claim.invoke(throne,mob.getUUID(),mob.blockPosition());
                    }catch(Exception ex){throw new RuntimeException(ex);}
                  }
                }
                log("SNOW_TEST dimension OK y="+y+" recipes="+level.getRecipeManager().getRecipes().stream().filter(r->r.id().getNamespace().equals("ice_world")).count());
            });
        }

        if(!ready||mc.level==null||mc.player==null||!mc.level.dimension().location().getNamespace().equals("ice_world"))return;
        frame++;
        if(frame==5){mc.options.hideGui=true;}
        if(frame%80==40||frame==229||frame==254||frame==570||frame==601){
            log("frame="+frame+" photon="+PhotonTimeline.activeCount()+" thunder="+mc.level.getThunderLevel(1));
            for(var ent:mc.level.entitiesForRendering())if(ent instanceof IceBoss boss){
                var anim=ESEntityRuntime.find(boss,AnimationComponent.class);
                log("host "+ent.getType().getDescriptionId()+" xyz="+ent.position()+" rot="+boss.getYRot()+" body="+boss.yBodyRot+" arrival="+boss.inArrival()+" clip="+(anim==null?"-":anim.clipName()+" bound="+anim.boundTrackCount()+" time="+anim.getTime()));
            }
        }
        if(frame==184||frame==218||frame==211||frame==228||frame==1134||frame==600||frame==77||frame==247||frame==388||frame==588||frame==733||frame==995){
            Screenshot.grab(mc.gameDirectory,"reign-"+frame+".png",mc.getMainRenderTarget(),msg->log(msg.getString()));
        }
        if(frame==220||frame==242||frame==550) {
            int f=frame;
            mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
                for(var ent:player.serverLevel().getAllEntities()) {
                    if(ent instanceof IceEmperor emp&&f!=550)emp.invokeStrike(f==220?1:0,player);
                    if(ent instanceof io.github.n1ming.iceworld.wardens.Sentinel w&&f==220)w.invokeStrike(0,player);
                    if(ent instanceof FrostTroll t&&f==220)t.invokeStrike(0,player);
                }
                if(f==220)queen.focusStaff(player);
                if(f==550)queen.invokeSpell(1,player);
            });
        }
        if(frame==258) mc.getSingleplayerServer().execute(()->{
            if(queen!=null) queen.setHealth(queen.getMaxHealth()*.45f);
        });
        if(frame==645)mc.getSingleplayerServer().execute(()->{
            if(queen!=null) queen.kill();
        });
        if(frame==1200){stopped=true;log("Done");mc.stop();}
    }
}
