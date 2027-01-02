package local.esmcptest;

import com.lowdragmc.entitystudio.runtime.entity.ESEntityRuntime;
import com.lowdragmc.entitystudio.runtime.prefab.AnimationComponent;
import io.github.n1ming.iceworld.boss.*;
import io.github.n1ming.iceworld.world.SnowWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import java.nio.file.*;
import java.util.*;

@Mod("esmcp_test")
public final class Smoke {
    private static final String[] NAMES={"snow_goddess","ice_emperor","frost_troll","cinder_wyrm",
            "bell_warden","thorn_matron","prism_weaver"};
    private static final int[] X={0,-32,32,-32,32,-32,32}, Z={8,0,0,-32,-32,32,32};
    private final IceBoss[] bosses=new IceBoss[7];
    private final Mob[] foes=new Mob[7], peaceful=new Mob[7];
    private final double[] moved=new double[7], resumed=new double[7];
    private final boolean[] acquired=new boolean[7], hit=new boolean[7];
    private float firstPhaseHealth;
    private final Vec3[] previous=new Vec3[7];
    private final Set<String> strides=new HashSet<>();
    private boolean opened, ready;
    private volatile boolean done;
    private int frame, failures;
    private long start=System.nanoTime();
    private ServerLevel world;

    public Smoke(){
        NeoForge.EVENT_BUS.addListener(this::client);
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(this::hurt);
    }
    private static void log(String message){com.mojang.logging.LogUtils.getLogger().info("PATROL "+message);}
    private void check(boolean ok,String message){
        if(!ok){failures++;log("FAIL "+message);}
    }
    private void client(ClientTickEvent.Post event){
        Minecraft mc=Minecraft.getInstance();
        if(done || Files.exists(Path.of("stop-test")) || System.nanoTime()-start>165_000_000_000L){
            mc.stop();return;
        }
        if(!opened && mc.screen instanceof TitleScreen && mc.getOverlay()==null){
            opened=true;
            var rules=new GameRules();
            rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false,null);
            rules.getRule(GameRules.RULE_MOBGRIEFING).set(false,null);
            var settings=new LevelSettings("Snowfield AI",GameType.CREATIVE,false,Difficulty.NORMAL,true,rules,WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel("patrol-"+System.currentTimeMillis(),settings,
                    new WorldOptions(42L,true,false),WorldPresets::createNormalWorldDimensions,mc.screen);
        }
        if(opened && !ready && mc.player!=null && mc.screen==null){
            ready=true;
            mc.mouseHandler.releaseMouse();
            var server=mc.getSingleplayerServer();
            server.execute(()->{
                world=server.getLevel(SnowWorld.KEY);
                var player=server.getPlayerList().getPlayers().getFirst();
                player.teleportTo(world,.5,172,-2.5f,0,6);
                world.setDayTime(16000);
                for(int i=0;i<7;i++){
                    BlockPos home=new BlockPos(X[i],172,Z[i]);
                    for(int x=-15;x<=15;x++)for(int z=-15;z<=15;z++)
                        world.setBlock(home.offset(x,-1,z),Blocks.SNOW_BLOCK.defaultBlockState(),2);
                    var type=BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("ice_world:"+NAMES[i]));
                    var boss=(IceBoss)type.create(world);
                    boss.moveTo(X[i]+.5,172.08,Z[i]+.5,180,0);
                    boss.bindToHall(home);
                    boss.getRandom().setSeed(71+i);
                    bosses[i]=boss;
                    previous[i]=boss.position();
                    world.addFreshEntity(boss);
                }
                log("ready");
            });
        }
        if(mc.level!=null && mc.level.dimension().equals(SnowWorld.KEY)){
            for(var e:mc.level.entitiesForRendering())if(e instanceof IceBoss boss){
                var anim=ESEntityRuntime.find(boss,AnimationComponent.class);
                if(anim!=null && anim.boundTrackCount()>0 && anim.clipName()!=null && anim.clipName().contains("/stride."))
                    strides.add(boss.getType().getDescriptionId());
            }
        }
    }
    private Mob mob(EntityType<? extends Mob> type, Vec3 at){
        Mob mob=type.create(world);
        mob.setNoAi(true);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(400);
        mob.setHealth(400);
        mob.moveTo(at.x,172,at.z,0,0);
        mob.setPersistenceRequired();
        world.addFreshEntity(mob);
        return mob;
    }
    private void hurt(LivingDamageEvent.Post event){
        if(world==null || event.getEntity().level()!=world || event.getNewDamage()<=0)return;
        for(int i=0;i<7;i++)if(event.getEntity()==foes[i] && event.getSource().getEntity()==bosses[i]){
            if(!hit[i])log("counter "+NAMES[i]+" tick="+frame+" damage="+event.getNewDamage());
            hit[i]=true;
        }
    }
    private void tick(ServerTickEvent.Post event){
        if(world==null||done)return;
        ++frame;
        for(int i=0;i<7;i++){
            IceBoss boss=bosses[i];
            if(boss.isRemoved())continue;
            double travel=boss.position().subtract(previous[i]).horizontalDistance();
            previous[i]=boss.position();
            if(frame<=280){
                if(boss.inArrival())check(travel<.01,NAMES[i]+" moved during entrance");
                else moved[i]+=travel;
                check(boss.getTarget()==null,NAMES[i]+" targeted creative player");
            }
            if(frame==281){
                log("distance "+NAMES[i]+" "+moved[i]);
                check(moved[i]>2.5,NAMES[i]+" failed to patrol");
                Vec3 inward=new Vec3(X[i]+.5-boss.getX(),0,Z[i]+.5-boss.getZ()).normalize();
                if(inward.lengthSqr()<.5)inward=new Vec3(0,0,-1);
                double range=i==2?7:i==1?2.7:5;
                foes[i]=mob(EntityType.IRON_GOLEM,boss.position().add(inward.scale(range)));
                peaceful[i]=mob(EntityType.COW,foes[i].position().add(inward.yRot(1.57f).scale(1.55)));
                check(boss.hurt(world.damageSources().mobAttack(foes[i]),3),NAMES[i]+" refused melee");
            }
            if(frame==460){
                check(acquired[i] && hit[i],NAMES[i]+" melee response");
                check(peaceful[i].getHealth()==400,NAMES[i]+" harmed bystander");
                foes[i].discard();
                peaceful[i].discard();
                acquired[i]=hit[i]=false;
            }
            if(frame==478)check(boss.getTarget()==null,NAMES[i]+" held discarded target");
            if(frame>=480 && frame<580)resumed[i]+=travel;
            if(frame==580){
                check(resumed[i]>1.5,NAMES[i]+" failed to resume");
                Vec3 inward=new Vec3(X[i]+.5-boss.getX(),0,Z[i]+.5-boss.getZ()).normalize();
                if(inward.lengthSqr()<.5)inward=new Vec3(0,0,1);
                foes[i]=mob(EntityType.SKELETON,boss.position().add(inward.scale(i==2?14:10)));
                var arrow=new Arrow(world,foes[i],new ItemStack(Items.ARROW),null);
                // Let the engine resolve the contact, including the giant's multipart hitbox.
                if(i==0)firstPhaseHealth=boss.getHealth();
                var aim=boss.getBoundingBox().getCenter().subtract(arrow.position());
                var intercept=aim.add(boss.getDeltaMovement().scale(aim.length()/3.2));
                arrow.setNoGravity(true);
                arrow.shoot(intercept.x,intercept.y,intercept.z,3.2f,0);
                world.addFreshEntity(arrow);
            }
            if(frame==770){
                if(i==0)check(firstPhaseHealth==boss.getHealth(),"lost first-phase projectile immunity");
                check(acquired[i] && hit[i],NAMES[i]+" ranged response");
                foes[i].discard();
                acquired[i]=hit[i]=false;
                if(i==0)boss.setHealth(boss.getMaxHealth()*.49f);
            }
            if(frame==1020 && i==0){
                check(((SnowGoddess)boss).divine(),"no second phase");
                foes[i]=mob(EntityType.IRON_GOLEM,boss.position().add(0,0,4));
                boss.hurt(world.damageSources().mobAttack(foes[i]),2);
            }
            if(foes[i]!=null && foes[i].isAlive() && boss.getTarget()==foes[i])acquired[i]=true;
        }
        if(frame==1210){
            check(acquired[0]&&hit[0],"second phase counter");
            foes[0].discard();
            for(int i=0;i<7;i++)if(i!=1)bosses[i].discard();
            var player=event.getServer().getPlayerList().getPlayers().getFirst();
            player.teleportTo(world,-31.5,172,.5,0,0);
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE,300,5));
            player.setGameMode(GameType.SURVIVAL);
        }
        if(frame==1240){
            var player=event.getServer().getPlayerList().getPlayers().getFirst();
            check(bosses[1].getTarget()==player,"survival acquisition");
            foes[1]=mob(EntityType.IRON_GOLEM,bosses[1].position().add(0,0,3));
            foes[1].doHurtTarget(bosses[1]);
        }
        if(frame==1255){
            check(bosses[1].getTarget()==foes[1] && hit[1],"counter did not preempt survival target");
            foes[1].discard();
        }
        if(frame==1280){
            var player=event.getServer().getPlayerList().getPlayers().getFirst();
            check(bosses[1].getTarget()==player,"failed to reacquire survival target");
            player.setGameMode(GameType.CREATIVE);
        }
        if(frame==1300){
            check(bosses[1].getTarget()==null,"continued attacking creative player");
            int result=failures;
            Minecraft.getInstance().execute(()->{
                log("finished failures="+result+" strides="+strides.size()+" "+strides);
                done=true;
            });
        }
    }
}
