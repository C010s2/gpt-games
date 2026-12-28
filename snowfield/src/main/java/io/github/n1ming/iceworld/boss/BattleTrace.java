package io.github.n1ming.iceworld.boss;

import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.world.BattleDebris;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;
import static java.lang.Math.*;

/** Short attacks share one small synced list per caster. No trace outlives its owner. */
@Mod.EventBusSubscriber(modid=IceWorld.ID)
public final class BattleTrace {
    public enum Kind {
        QUAKE(55),SWEEP(23),BOULDER(23),IMPACT(16),BLADE(14),GATE(10),TRAP(29);
        public final int duration;
        Kind(int ticks){duration=ticks;}
    }
    public record Arc(Kind kind,Vec3 from,Vec3 vector,long start){
        public double age(long now,float partial){return now-start+partial;}
        public Vec3 blade(double age){return from.add(vector.normalize().scale(min(vector.length(),.86*age)));}
        public double radius(double age){return min(14,max(0,(age-30)*.95));}
        public Vec3 ridge(int i){
            double a=2*PI*i/30.;
            return from.add(cos(a)*13.4,0,sin(a)*13.4);
        }
        CompoundTag encode(){
            var n=new CompoundTag();
            n.putInt("k",kind.ordinal());n.putLong("t",start);
            n.putDouble("x",from.x);n.putDouble("y",from.y);n.putDouble("z",from.z);
            n.putFloat("a",(float)vector.x);n.putFloat("b",(float)vector.y);n.putFloat("c",(float)vector.z);
            return n;
        }
        static Arc read(CompoundTag n){
            return new Arc(Kind.values()[n.getInt("k")],
                new Vec3(n.getDouble("x"),n.getDouble("y"),n.getDouble("z")),
                new Vec3(n.getFloat("a"),n.getFloat("b"),n.getFloat("c")),n.getLong("t"));
        }
    }
    private final IceBoss owner;
    private final EntityDataAccessor<CompoundTag> slot;
    private final Map<Arc,Set<UUID>> active=new LinkedHashMap<>();
    private List<Arc> visible=List.of();
    private CompoundTag previous;
    BattleTrace(IceBoss owner,EntityDataAccessor<CompoundTag> slot){
        this.owner=owner;this.slot=slot;
    }
    public List<Arc> view(){
        CompoundTag tag=owner.getEntityData().get(slot);
        if(previous!=tag){
            var list=tag.getList("list",Tag.TAG_COMPOUND);
            var copies=new ArrayList<Arc>();
            for(int i=0;i<list.size();i++)copies.add(Arc.read(list.getCompound(i)));
            previous=tag;visible=List.copyOf(copies);
        }
        return visible;
    }
    private void sync(){
        var n=new CompoundTag();var list=new ListTag();
        for(var arc:active.keySet())list.add(arc.encode());
        n.put("list",list);owner.getEntityData().set(slot,n);
    }
    void begin(Kind kind,Vec3 from,Vec3 vector){
        Arc arc=new Arc(kind,from,vector,owner.level().getGameTime());
        active.put(arc,new HashSet<>());sync();
    }
    void blade(Vec3 direction,UUID primary){
        Vec3 from=owner.position().add(0,.98,0);
        Vec3 target=from.add(direction.scale(10.8));
        Vec3 end=owner.level().clip(new ClipContext(from,target,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner)).getLocation();
        if(end.distanceToSqr(from)<.16)return;
        Arc arc=new Arc(Kind.BLADE,from,end.subtract(from),owner.level().getGameTime());
        Set<UUID> victims=new HashSet<>();victims.add(primary);
        active.put(arc,victims);sync();
    }
    void step(){
        if(!(owner.level() instanceof ServerLevel world))return;
        if(active.isEmpty())return;
        if(!owner.isAlive()){active.clear();sync();return;}
        boolean changed=false;
        for(var it=active.entrySet().iterator();it.hasNext();){
            var entry=it.next();
            Arc arc=entry.getKey();
            int age=(int)(world.getGameTime()-arc.start());
            if(age>arc.kind.duration || age<0){it.remove();changed=true;continue;}
            switch(arc.kind){
                case QUAKE -> quake(world,arc,age,entry.getValue());
                case BLADE -> bladeHit(world,arc,age,entry.getValue());
                case TRAP -> trap(world,arc,age,entry.getValue());
                default -> {}
            }
        }
        if(changed)sync();
    }
    private void quake(ServerLevel world,Arc arc,int age,Set<UUID> hit){
        if(age<30 || age>45)return;
        double r=arc.radius(age);
        for(var p:owner.nearby(arc.from,14,5)){
            Vec3 d=p.position().subtract(arc.from);
            if(abs(d.horizontalDistance()-r)>.82 || !hit.add(p.getUUID()))continue;
            if(p.onGround() || d.y<.65)owner.hit(p,15,60,.91,.78);
        }
        if(age==45 && net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(world,owner)){
            Vec3 center=owner.hallCenter();
            if(center!=null){
                BlockPos base=BlockPos.containing(center);
                for(int i=0;i<30;i++)if(i%5<3)
                    BattleDebris.RIDGE.place(world,base,arc.ridge(i),i%5==1?3:2,null);
            }
            world.playSound(null,BlockPos.containing(arc.from),SoundEvents.DEEPSLATE_BREAK,SoundSource.HOSTILE,3,.55f);
        }
    }
    private boolean clear(ServerLevel world,Vec3 from,Vec3 to){
        return world.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner)).getType()==HitResult.Type.MISS;
    }
    private void bladeHit(ServerLevel world,Arc arc,int age,Set<UUID> hit){
        if(age<1 || age>13)return;
        Vec3 at=arc.blade(age),forward=arc.vector.normalize();
        for(var p:owner.nearby(at,2.26,1.7)){
            Vec3 d=p.position().subtract(at);
            double depth=d.dot(forward),width=abs(d.dot(forward.cross(new Vec3(0,1,0))));
            if(abs(depth+.17*width*width)>.78 || width>1.95 || !clear(world,arc.from,p.getBoundingBox().getCenter())
                || !hit.add(p.getUUID()))continue;
            if(owner.hit(p,5,45,.24,.12))p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,24),owner);
        }
    }
    private void trap(ServerLevel world,Arc arc,int age,Set<UUID> hit){
        if(age<11 || age>20)return;
        if(age==11)world.playSound(null,BlockPos.containing(arc.from),SoundEvents.GLASS_BREAK,SoundSource.HOSTILE,1.7f,.78f);
        for(var p:owner.nearby(arc.from,2.15,1.6)){
            if(!clear(world,arc.from.add(0,.48,0),p.getBoundingBox().getCenter()) || !hit.add(p.getUUID()))continue;
            if(owner.hit(p,4,32,0,0))p.addEffect(new MobEffectInstance(Bosses.ROOTED.get(),9),owner);
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void impact(ProjectileImpactEvent event){
        var shot=event.getProjectile();
        if(!(shot.level() instanceof ServerLevel world))return;
        if(!(event.getRayTraceResult() instanceof BlockHitResult hit) || hit.getType()!=HitResult.Type.BLOCK)return;
        if(shot instanceof Arrow && shot.getOwner() instanceof IceEmperor emperor && emperor.isAlive()){
            if(shot.getPersistentData().getBoolean("ice_world:trap"))return;
            shot.getPersistentData().putBoolean("ice_world:trap",true);
            Vec3 probe=hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(.12));
            var floor=world.clip(new ClipContext(probe,probe.add(0,-3.25,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,shot));
            if(floor.getType()==HitResult.Type.BLOCK && floor.getDirection()==net.minecraft.core.Direction.UP)
                emperor.arts().begin(Kind.TRAP,floor.getLocation(),Vec3.ZERO);
        }else if(shot instanceof FrostOrb && shot.getOwner() instanceof FrostTroll troll && troll.isAlive()){
            troll.arts().begin(Kind.IMPACT,hit.getLocation(),Vec3.ZERO);
        }
    }
}
