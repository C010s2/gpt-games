package io.github.n1ming.iceworld.boss;

import com.lowdragmc.entitystudio.runtime.entity.*;
import com.lowdragmc.entitystudio.runtime.prefab.*;
import io.github.n1ming.iceworld.Gear;
import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.wardens.Sentinel;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLPaths;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** EntityStudio supplies the body. Movement, damage and target selection remain server authoritative. */
public final class CourtAvatars {
    private static final String SLOT="ice_world_court";
    private static final String[] WARDENS={"varkos","mortimer","rosalind","sybil"};
    private static final Map<String,String> STRIKES=new HashMap<>();
    private static final Map<String,ResourceLocation> FORMS=new HashMap<>();
    private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();

    private static InputStream resource(String name) throws IOException {
        var stream=CourtAvatars.class.getResourceAsStream("/snowfield_es/"+name);
        if(stream==null)throw new FileNotFoundException(name);
        return stream;
    }
    /** Import files on first run only. Native EntityStudio edits survive restarts. */
    public static void install(){
        var root=FMLPaths.GAMEDIR.get().resolve("ldlib2/assets").toAbsolutePath().normalize();
        try(var lines=new BufferedReader(new InputStreamReader(resource("entries.txt"),java.nio.charset.StandardCharsets.UTF_8))){
            for(String file:lines.lines().toList()){
                var target=root.resolve(file).normalize();
                if(!target.startsWith(root.resolve("ice_world")))throw new IOException(file);
                if(!Files.exists(target)){
                    Files.createDirectories(target.getParent());
                    Path stage=Files.createTempFile(target.getParent(),".snow-",".part");
                    try(var source=resource(file)){
                        Files.copy(source,stage,StandardCopyOption.REPLACE_EXISTING);
                        Files.move(stage,target);
                    } finally { Files.deleteIfExists(stage); }
                }
                if(file.endsWith(".esprefab")){
                    String name=target.getFileName().toString().replace(".esprefab","");
                    FORMS.put(name,IceWorld.id("reign/"+name));
                }else if(file.endsWith(".es_animation.nbt")&&!file.matches(".*/(idle|stride|whirl|ward)\\.es_animation\\.nbt")){
                    String folder=target.getParent().getParent().getFileName().toString();
                    STRIKES.put(folder.substring(0,folder.lastIndexOf('_')),"file(./ldlib2/assets/"+file+")");
                }
            }
            if(FORMS.size()!=9||!STRIKES.keySet().equals(FORMS.keySet()))throw new IOException("Incomplete Snowfield cast");
            LOG.info("Snowfield Studio loaded {} forms with {} combat clips",FORMS.size(),STRIKES.size());
        }catch(IOException problem){throw new UncheckedIOException(problem);}
    }

    private static String form(IceBoss boss){
        if(boss instanceof Sentinel guard)return WARDENS[guard.kind()];
        if(boss instanceof SnowGoddess q)return q.divine()?"elowen_eclipse":"elowen";
        if(boss instanceof IceEmperor)return boss.action()==IceBoss.AIM||boss.getMainHandItem().is(Gear.BOW.get())?"aldric_bow":"aldric";
        return "brogarn";
    }

    private AnimationComponent animator;
    private String idle;
    private String track;
    private int movingUntil;
    private int lastAction;
    void step(IceBoss boss){
        var host=IESEntity.of(boss);
        boolean cinematic=boss.inArrival()||boss.isDeadOrDying()||boss instanceof SnowGoddess queen && queen.transforming();
        var mount=host.esMount(SLOT);
        if(!boss.level().isClientSide){
            if(cinematic){
                if(mount!=null)host.removeESMount(SLOT);
                return;
            }
            ResourceLocation wanted=FORMS.get(form(boss));
            if(mount==null||!mount.prefab().equals(wanted)){
                var next=new ESMount(SLOT,wanted,ESMountFlags.HIDE_HOST_RENDER);
                if(mount==null)host.addESMount(next);else host.updateESMount(next);
            }
            return;
        }
        var tree=mount==null?null:host.esInstance(SLOT);
        if(cinematic || tree==null || tree.isDestroyed()){
            animator=null; track=null;
            return;
        }
        var clip=tree.root().getComponentInChildren(AnimationComponent.class);
        if(clip==null)return;
        if(animator!=clip){
            animator=clip;
            idle=clip.clipName();
            track=null;
            lastAction=-1;
        }
        int action=boss.action();
        String name=mount.prefab().getPath().substring("reign/".length());
        boolean cast=action!=IceBoss.IDLE;
        if(boss instanceof Sentinel s)cast=s.castClock()>0;
        if(boss instanceof SnowGoddess q)cast=q.staffTicks()>=0||q.currentCast()!=null;
        double travel=Math.hypot(boss.getX()-boss.xo,boss.getZ()-boss.zo);
        if(travel>.042 && travel<2.5)movingUntil=boss.tickCount+4;
        String next=cast?"attack":boss.tickCount<movingUntil?"stride":"idle";
        if(boss instanceof SnowGoddess q && q.currentCast()!=null){
            next=switch(q.currentCast().spell()){
                case MIRRORS, DANCE, SPOKES, TEMPEST -> "whirl";
                case AEGIS, HALO, GRAVITY -> "ward";
                default -> "attack";
            };
        }
        if(!next.equals(track) || cast && action!=lastAction){
            String attack=STRIKES.get(name);
            if(attack==null)return;
            String ref=switch(next){
                case "attack" -> attack;
                case "idle" -> idle;
                default -> attack.substring(0,attack.lastIndexOf('/')+1)+next+".es_animation.nbt)";
            };
            if(ref!=null&&!ref.isEmpty()){
                clip.playAnimation(ref);
                clip.setPlayRate(cast?rate(boss,next):1);
            }
            track=next;
        }
        lastAction=action;
    }
    private static float rate(IceBoss boss,String track){
        if(boss instanceof IceEmperor)return boss.action()==IceBoss.AIM?2.69f:3.8f;
        if(boss instanceof Sentinel s)return switch(s.kind()){case 0->48f;case 1->74f;case 2->56.8f;default->37.4f;}/Math.max(1,s.castDuration());
        if(boss instanceof SnowGoddess q){
            if(!q.divine())return 3.41f;
            float frames=switch(track){case "ward"->50;case "whirl"->32;default->51.2f;};
            return q.currentCast()==null?1f:frames/Math.max(1,q.currentCast().windup());
        }
        return 1.45f;
    }
}
