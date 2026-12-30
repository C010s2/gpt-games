package io.github.n1ming.iceworld.client;

import com.mojang.logging.LogUtils;
import io.github.n1ming.iceworld.Gear;
import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import java.util.*;
import static java.lang.Math.*;

/** One clock per lane. Sample synchronized casts, never start a new emitter per tick. */
@Mod.EventBusSubscriber(modid=IceWorld.ID, value=Dist.CLIENT)
public final class PhotonTimeline {
    private static final Logger LOG = LogUtils.getLogger();
    private static final int LIMIT = 44;
    private static final Map<Key, Play> plays = new LinkedHashMap<>();
    private static final Map<Integer, Arrow> arrows = new LinkedHashMap<>();
    private static final Set<String> invalid = new HashSet<>();
    private static ClientLevel scene;
    private static long epoch, sequence;

    private PhotonTimeline() {}
    private record Key(UUID owner, String lane) { }
    private static Key burst(long id) { return new Key(new UUID(0, id), "burst"); }
    private record Arrow(long born, boolean full, UUID uuid) { }

    private static final class Play {
        final PhotonStage stage;
        final String cue;
        final int duration, color;
        final boolean automatic;
        final long born;
        Vec3 center, forward;
        float radius;
        int age;
        long seen;
        Play(String cue, int duration, Vec3 at, Vec3 forward, float radius, int color, boolean automatic) {
            this.cue=cue;
            this.duration=duration;
            this.center=at;
            this.forward=forward;
            this.radius=radius;
            this.color=color;
            this.automatic=automatic;
            this.born=epoch;
            String family=cue.substring(0,cue.indexOf('_'));
            stage=new PhotonStage(scene,family,PhotonScore.variant(cue),at);
        }
        void sample() {
            PhotonScore.sample(stage,cue,age,duration,center,forward,radius,color);
        }
    }

    private static void clear() {
        for (Play play : plays.values()) play.stage.close();
        plays.clear();
        arrows.clear();
        scene=null;
    }

    private static boolean ready() {
        var level = Minecraft.getInstance().level;
        if (scene!=level) { clear(); scene=level; }
        return scene!=null;
    }

    @SubscribeEvent public static void leave(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ClientLevel level && scene==level) clear();
    }

    @Mod.EventBusSubscriber(modid=IceWorld.ID, bus=Mod.EventBusSubscriber.Bus.MOD, value=Dist.CLIENT)
    public static final class Reload {
        @SubscribeEvent public static void register(RegisterClientReloadListenersEvent event) {
            event.registerReloadListener((ResourceManagerReloadListener) resources -> {
                clear();
                PhotonStage.reload();
                invalid.clear();
            });
        }
    }

    public static int activeCount() { return plays.size(); }

    private static void stop(Key key) {
        Play old = plays.remove(key);
        if (old!=null) old.stage.close();
    }

    private static void bind(Key key, String cue, int age, int duration, Vec3 center, Vec3 dir,
                             float radius, int color, boolean automatic) {
        if (age<0 || age>=duration || invalid.contains(cue)) return;
        Play p=plays.get(key);
        if (p!=null && (!cue.equals(p.cue) || p.duration!=duration || age<p.age ||
                p.center.distanceToSqr(center)>64 || age-p.age>6)) {
            stop(key);
            p=null;
        }
        if (p==null) {
            if (plays.size()>=LIMIT) {
                Key first=plays.keySet().stream().filter(k -> !"ceremony".equals(k.lane)).findFirst().orElse(null);
                if (first==null) return;
                stop(first);
            }
            try {
                p=new Play(cue,duration,center,dir,radius,color,automatic);
                plays.put(key,p);
            } catch (RuntimeException ex) {
                invalid.add(cue);
                LOG.error("Snowfield Photon failed to start {}. Check the .fx resource and installed Photon version.",cue,ex);
                return;
            }
        }
        p.seen=epoch;
        p.age=age;
        p.center=center;
        p.forward=dir;
        p.radius=radius;
        p.sample();
    }

    static void track(Entity owner, String lane, String cue, int age, int duration,
                      Vec3 position, float radius, float yawDegrees) {
        bind(new Key(owner.getUUID(),lane),cue,age,duration,position,Vec3.directionFromRotation(0,yawDegrees),radius,0,false);
    }

    static void track(Entity owner, String lane, String cue, int age, int duration,
                      Vec3 position, float radius, Vec3 direction) {
        bind(new Key(owner.getUUID(),lane),cue,age,duration,position,direction.normalize(),radius,0,false);
    }

    private static long once(String cue,int ticks,Vec3 at,Vec3 dir,float radius,int color) {
        long id=++sequence;
        bind(burst(id),cue,0,ticks,at,dir,radius,color,true);
        return id;
    }

    public static double progress(long id,float partial) {
        Play p=plays.get(burst(id));
        return p==null?1:min(1,(p.age+partial)/p.duration);
    }

    public static long weapon(String kind,int rgb,Vec3 at,Vec3 end,boolean melee) {
        if (!ready()) return 0;
        Vec3 delta=end.subtract(at);
        Vec3 dir=delta.lengthSqr()<.0001?new Vec3(0,0,1):delta.normalize();
        if (melee) return once("armory_melee",10,end,dir,1.1f,rgb);
        float radius=switch(kind) {
            case "GLACIER","DISC" -> 7;
            case "AURORA","TIDE" -> 8;
            case "CHIME" -> 6;
            case "SUN","ARC","LANCE","DAWN","RAPIER" -> (float)max(4,min(26,delta.length()));
            default -> 5;
        };
        return once("armory_"+kind,22,at,dir,radius,rgb);
    }

    public static void arrow(int id,Vec3 at,Vec3 velocity,boolean hit,boolean full) {
        if (!ready()) return;
        Vec3 axis=velocity.lengthSqr()<.0001?new Vec3(0,0,1):velocity.normalize();
        if (hit) {
            Arrow old=arrows.remove(id);
            if (old!=null && old.uuid!=null) stop(new Key(old.uuid,"arrow"));
            once("bow_hit",full?22:14,at,axis,full?3.35f:1.7f,0);
        } else {
            if (arrows.containsKey(id)) return;
            if (arrows.size()>=24) arrows.remove(arrows.keySet().iterator().next());
            arrows.put(id,new Arrow(epoch,full,null));
            once("bow_release",10,at.add(axis.scale(1.3)),axis,full?1.15f:.66f,0);
        }
    }

    private static void bows(Vec3 eye) {
        for (var player : scene.players()) {
            if (!player.isUsingItem() || player.isInvisible() || player.distanceToSqr(eye)>2500 ||
                    !player.getUseItem().is(Gear.BOW.get())) continue;
            boolean local=player==Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson();
            Vec3 dir=player.getLookAngle();
            Vec3 pos=player.getEyePosition().add(dir.scale(local?2.4:1.15));
            bind(new Key(player.getUUID(),"draw"),"bow_draw",player.getTicksUsingItem(),72000,pos,dir,local?.72f:.57f,0,false);
        }
        var it=arrows.entrySet().iterator();
        while (it.hasNext()) {
            var pair=it.next();
            Arrow shot=pair.getValue();
            int age=(int)(epoch-shot.born);
            if (age>=150) { it.remove(); continue; }
            if (!(scene.getEntity(pair.getKey()) instanceof AbstractArrow a) || a.getDeltaMovement().lengthSqr()<.02) {
                if (age>6 || shot.uuid!=null) it.remove();
                continue;
            }
            if (shot.uuid!=null && !shot.uuid.equals(a.getUUID())) { it.remove(); continue; }
            if (shot.uuid==null) pair.setValue(new Arrow(shot.born,shot.full,a.getUUID()));
            bind(new Key(a.getUUID(),"arrow"),"bow_flight",age,150,a.position(),a.getDeltaMovement().normalize(),
                    shot.full?.215f:.12f,0,false);
        }
    }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase!=TickEvent.Phase.END || !ready()) return;
        var mc=Minecraft.getInstance();
        if (mc.isPaused() || mc.player==null) return;
        epoch++;
        Vec3 eye=mc.gameRenderer.getMainCamera().getPosition();
        PhotonBossCues.collect(scene,eye);
        bows(eye);
        var it=plays.values().iterator();
        while (it.hasNext()) {
            Play p=it.next();
            if (p.automatic) {
                p.age=(int)(epoch-p.born);
                if (p.age<p.duration) { p.sample(); continue; }
            } else if (p.seen==epoch) continue;
            p.stage.close();
            it.remove();
        }
    }
}
