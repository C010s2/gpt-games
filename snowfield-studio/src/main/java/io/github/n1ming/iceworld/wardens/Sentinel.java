package io.github.n1ming.iceworld.wardens;

import io.github.n1ming.iceworld.boss.*;
import net.minecraft.core.particles.*;
import net.minecraft.network.syncher.*;
import net.minecraft.sounds.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import org.joml.Vector3f;
import java.util.*;
import static java.lang.Math.*;

/** Four territorial bosses. Collision volumes are resolved on the server only. */
public final class Sentinel extends IceBoss {
    private static final EntityDataAccessor<Integer> CAST_ID=SynchedEntityData.defineId(Sentinel.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CLOCK=SynchedEntityData.defineId(Sentinel.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DX=SynchedEntityData.defineId(Sentinel.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DZ=SynchedEntityData.defineId(Sentinel.class,EntityDataSerializers.FLOAT);
    private static final int[] LENGTH={31,32,30,43,36,38,34,40,36,27,35,43,31,39,30,40};
    private static final int[] DAMAGE={11,10,9,14,12,10,8,13,8,9,7,12,8,10,9,12};
    private final int kind;
    private int cooldown=12, sequence;
    Sentinel(EntityType<? extends Sentinel> type, Level world,int i) {
        super(type,world,160+i*15,false);
        kind=i;
        getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT).setBaseValue(1.3f);
    }
    @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder){
        super.defineSynchedData(builder);
        builder.define(CAST_ID,-1);builder.define(CLOCK,0);
        builder.define(DX,0f);builder.define(DZ,0f);
    }
    public int kind(){return kind;}
    public int castClock(){return entityData.get(CLOCK);}
    public int castId(){return entityData.get(CAST_ID);}
    public Vec3 castDelta(){return new Vec3(entityData.get(DX),0,entityData.get(DZ));}
    @Override public int arrivalDuration(){return Wardens.IN[kind];}
    @Override public int departureDuration(){return Wardens.OUT[kind];}
    @Override protected boolean ownCeremony(){return true;}
    public int spellIndex(){return isAlive() && entityData.get(CLOCK)>0?entityData.get(CAST_ID):-1;}
    public int castDuration(){return castId()<0?0:LENGTH[4*kind+castId()];}
    public float castProgress(){return spellIndex()<0?0:1-entityData.get(CLOCK)/(float)castDuration();}
    @Override public AABB getBoundingBoxForCulling(){return super.getBoundingBoxForCulling().inflate(castId()>=0?54:7);}
    @Override public boolean isPushable(){return false;}
    @Override public boolean fireImmune(){return kind==0||super.fireImmune();}
    @Override public void makeStuckInBlock(BlockState state,Vec3 drag){
        if(kind==3 && state.getBlock() instanceof WebBlock
                || kind==2 && state.getBlock() instanceof SweetBerryBushBlock)return;
        super.makeStuckInBlock(state,drag);
    }
    @Override public boolean isInvulnerableTo(DamageSource source){
        return kind==2 && source.is(DamageTypes.SWEET_BERRY_BUSH) || super.isInvulnerableTo(source);
    }

    static SoundEvent cue(int k,boolean impact) {
        return switch(k){
            case 0->impact?SoundEvents.ENDER_DRAGON_GROWL:SoundEvents.FIRECHARGE_USE;
            case 1->impact?SoundEvents.BELL_BLOCK:SoundEvents.BELL_RESONATE;
            case 2->impact?SoundEvents.AZALEA_LEAVES_BREAK:SoundEvents.EVOKER_PREPARE_SUMMON;
            default->impact?SoundEvents.AMETHYST_CLUSTER_BREAK:SoundEvents.SPIDER_AMBIENT;
        };
    }

    @Override public void tick(){
        super.tick();
        if(isRemoved())return;
        if(level().isClientSide){if(!isInvisible())effects();return;}
        int clock=castClock();
        if(isAlive() && !inArrival()){
            if(clock>0){
                halt();
                if(clock==1)release(kind*4+castId(),castDelta());
                else entityData.set(CLOCK,clock-1);
            }else if(clock<0){
                entityData.set(CLOCK,clock+1);
                if(clock==-1){entityData.set(CAST_ID,-1);pose(IDLE);}
            }
        }
        if(isAlive() && hallCenter()!=null){
            Vec3 center=hallCenter(),flat=position().subtract(center).multiply(1,0,1);
            if(flat.lengthSqr()>11.5*11.5){
                Vec3 dst=center.add(flat.normalize().scale(11.5));
                setPos(dst.x,getY(),dst.z);setDeltaMovement(Vec3.ZERO);
            }
        }
        if(inArrival()||isDeadOrDying()){
            boolean arriving=inArrival();
            int t=arriving?arrivalTicks():departureTicks();
            int end=arriving?arrivalDuration():departureDuration();
            if(t==1||t==end*2/3)playSound(cue(kind,t>1),3.5f,arriving?.77f:.48f);
            if(kind==1 && t%19==0)playSound(SoundEvents.ANVIL_LAND,2,arriving?.6f+t*.012f:1.5f-t*.01f);
            if(t==end-9)playSound(switch(kind){
                case 0->SoundEvents.GENERIC_EXPLODE.value();case 1->SoundEvents.IRON_GOLEM_DEATH;
                case 2->SoundEvents.CHORUS_FLOWER_GROW;default->SoundEvents.GLASS_BREAK;
            },3,arriving?1.16f:.62f);
        }
    }

    @Override protected void customServerAiStep(){
        super.customServerAiStep();
        if(inArrival())return;
        int time=castClock();
        if(time>0){halt();return;}
        var target=getTarget();
        if(target==null||!target.isAlive()){
            if(time<0){halt();return;}
            pose(IDLE);
            patrol(getDeltaMovement().y);
            return;
        }
        if(!hasLineOfSight(target)){
            if(time<0){halt();return;}
            if(tickCount%12==0)getNavigation().moveTo(target,1.05);
            return;
        }
        getNavigation().stop();
        face(target);
        Vec3 toward=target.position().subtract(position()).multiply(1,0,1);
        if(toward.length()>(kind==2?7:5) && time>=0) {
            Vec3 v=toward.normalize().scale(kind==1?.15:kind==3?.32:.23);
            setDeltaMovement(v.x,getDeltaMovement().y,v.z);
        } else halt();
        if(--cooldown>0)return;
        int id=(sequence++)%4;
        if(toward.length() > 19 && id!=3)id=3;
        invokeStrike(id,target);
    }
    public boolean invokeStrike(int id,LivingEntity target){
        if(level().isClientSide || target==null || id<0 || id>3 || !isAlive() || inArrival() || castClock()!=0)return false;
        Vec3 toward=target.position().subtract(position()).multiply(1,0,1);
        if(toward.lengthSqr()<.1)toward=new Vec3(0,0,1);
        else if(toward.length()>31)toward=toward.normalize().scale(31);
        halt();
        pose(id==0?STRIKE:id==1?SLAM:CAST);
        entityData.set(DX,(float)toward.x);entityData.set(DZ,(float)toward.z);
        entityData.set(CAST_ID,id);entityData.set(CLOCK,LENGTH[kind*4+id]);
        playSound(cue(kind,false),2.5f,.73f+id*.11f);
        playSound(BattleFloor.sound(kind*4+id,false),2.2f,.84f+id*.14f);
        return true;
    }
    private void halt(){setDeltaMovement(0,getDeltaMovement().y,0);}

    /** A disc/annulus, or an oriented rectangle in the local plane. */
    private record Zone(Vec3 at,Vec3 direction,double outer,double inner){
        boolean contains(Vec3 point){
            Vec3 d=point.subtract(at).multiply(1,0,1);
            if(direction==null)return d.lengthSqr()<=outer*outer && d.lengthSqr()>=inner*inner;
            return abs(d.dot(direction))<=outer && abs(d.x*direction.z-d.z*direction.x)<=inner;
        }
    }
    private static Zone disc(Vec3 c,double r){return new Zone(c,null,r,0);}
    private List<Zone> pattern(int id,Vec3 target){
        Vec3 c=position(), d=target.normalize(),side=new Vec3(d.z,0,-d.x),mark=c.add(target);
        List<Zone> result=new ArrayList<>(10);
        switch(id){
            case 0 -> { // widening breath
                for(int j=1;j<=7;j++)result.add(disc(c.add(d.scale(j*2.8)),1.7+j*.59));
            }
            case 1 -> {
                for(int j=-1;j<=1;j++)result.add(new Zone(c.add(side.scale(j*6)).add(d.scale(7)),d,15,1.6));
            }
            case 2 -> result.add(new Zone(c,null,14,4.3));
            case 3 -> {
                result.add(disc(mark,4.5));
                for(int j=0;j<5;j++)result.add(disc(mark.add(d.yRot(j*1.256637f).scale(7)),2.1));
            }
            case 4 -> result.add(new Zone(c.add(d.scale(5)),d,15,3.9));
            case 5 -> result.add(disc(c,19));
            case 6 -> {result.add(disc(c,7));result.add(new Zone(c,null,22,13));}
            case 7 -> {result.add(new Zone(mark,d,20,2));result.add(new Zone(mark,side,20,2));}
            case 8 -> {
                result.add(disc(mark,3.6));
                for(int j=0;j<7;j++)result.add(disc(mark.add(d.yRot(j*.897598f).scale(6)),2.3));
            }
            case 9 -> {
                for(int j=-1;j<=1;j++) {
                    Vec3 fan=d.yRot(j*.56f);
                    result.add(new Zone(c.add(fan.scale(11)),fan,11,1.5));
                }
            }
            case 10 -> result.add(new Zone(c,null,17,5));
            case 11 -> { result.add(disc(mark,4.4));result.add(disc(c.subtract(target),4.4));result.add(disc(c,6)); }
            case 12 -> result.add(disc(mark,5.2));
            case 13 -> {
                for(int j=-1;j<=1;j++){
                    result.add(new Zone(mark.add(d.scale(j*6)),side,15,1.3));
                    result.add(new Zone(mark.add(side.scale(j*6)),d,15,1.3));
                }
            }
            case 14 -> {
                for(int j=0;j<4;j++)result.add(new Zone(c,d.yRot(j*.7853982f),20,1.5));
            }
            case 15 -> {
                result.add(disc(mark,4));
                result.add(new Zone(mark,null,12,8));
            }
        }
        return result;
    }
    private void release(int id,Vec3 target){
        List<Zone> zones=pattern(id,target);
        playSound(cue(kind,true),3,.72f+.1f*(id%4));
        if(id==5)playSound(SoundEvents.WARDEN_SONIC_BOOM,3,.72f);
        boolean enraged=getHealth()<getMaxHealth()*.5;
        for(LivingEntity p:nearby(position(),42,11)){
            if(!hasLineOfSight(p)||zones.stream().noneMatch(z->z.contains(p.position())))continue;
            if(id==5 && p.getY()>getY()+.51)continue;
            if(!hit(p,DAMAGE[id]+(enraged?1:0),0,id==6||id==14?-.95:id==2?1.2:.14,id==1||id==4?.61:.15))continue;
            switch(id){
                case 0,3 -> p.igniteForSeconds(id==0?4:6);
                case 1,6 -> p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN,85,1),this);
                case 4,7 -> p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,65),this);
                case 8,11 -> p.addEffect(new MobEffectInstance(MobEffects.POISON,70),this);
                case 9,12 -> p.addEffect(new MobEffectInstance(Bosses.ROOTED,20),this);
                case 10 -> heal(12);
                case 13,15 -> p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,55,2),this);
            }
        }
        playSound(BattleFloor.sound(id,true),2.7f,.79f+.09f*(id%4));
        Vec3 centerPoint=hallCenter();
        if(centerPoint!=null && net.neoforged.neoforge.event.EventHooks.canEntityGrief(level(),this)){
            var terrain=new BattleFloor.Field(serverLevel(),centerPoint,this);
            for(Zone zone:zones){
                if(zone.direction==null){
                    int steps=zone.outer>10?16:zone.outer>5?9:5;
                    double radius=zone.outer*(kind==1?.92:.77);
                    for(int n=0;n<steps;n++){
                        double angle=n*Math.PI*2/steps+.24*(id%4);
                        terrain.place(zone.at.add(radius*Math.cos(angle),0,radius*Math.sin(angle)));
                    }
                }else{
                    int step=kind==1?5:kind==3?4:3;
                    for(int d=-(int)zone.outer;d<=zone.outer;d+=step)terrain.place(zone.at.add(zone.direction.scale(d)));
                }
            }
        }
        if(id==15) {
            Vec3 destination=position().add(target.scale(.72));
            var center=hallCenter();
            if(center!=null && destination.distanceToSqr(center)>110)
                destination=center.add(destination.subtract(center).normalize().scale(10));
            if(level().noCollision(this,getBoundingBox().move(destination.subtract(position())))){
                Vec3 focus=position().add(target);
                teleportTo(destination.x,destination.y,destination.z);
                entityData.set(DX,(float)(focus.x-getX()));
                entityData.set(DZ,(float)(focus.z-getZ()));
            }
        }
        cooldown=enraged?21:33;
        entityData.set(CLOCK,-10);
    }

    private static ParticleOptions dust(int color,float size) {
        return new DustParticleOptions(new Vector3f((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f),size);
    }
    private void mote(ParticleOptions particle,Vec3 v,double dx,double dy,double dz){
        level().addParticle(particle,true,v.x,v.y,v.z,dx,dy,dz);
    }
    // Ceremony particles are independent of the attack geometry.
    private void effects(){
        boolean arriving=inArrival(),dead=isDeadOrDying();
        if(!arriving && !dead)return;
        ParticleOptions ink=dust(Wardens.TINT[kind],1.52f), light=dust(Wardens.LIGHT[kind],1.28f);
        ParticleOptions sparks=switch(kind){case 0->ParticleTypes.FLAME;case 1->ParticleTypes.WAX_ON;case 2->ParticleTypes.CHERRY_LEAVES;default->ParticleTypes.END_ROD;};
        double t=arriving?arrivalTicks()/(double)arrivalDuration():departureTicks()/(double)departureDuration();
        // Keep the material flecks between the larger Photon shapes.
        for(int i=0;i<9;i++){
            double u=random.nextDouble(),a=2*PI*u;
            double r,h;
            switch(kind){
                case 0 -> {
                    r=arriving?(.4+11*t)*random.nextDouble():1+12*t;
                    h=arriving?9*sin(t*PI)*pow(random.nextDouble(),2):.4+6*sin(t*PI)*random.nextDouble();
                }
                case 1 -> {
                    r=1+14*((t*3+(i%3)/3.)%1);
                    h=.2+(arriving?1-t:t)*10*(1-r/16);
                }
                case 2 -> {
                    r=(4.2+2.7*sin(5*a))*(arriving?1-t:t)+1;
                    h=arriving?8*t*random.nextDouble():10*t;
                    a+=t*6;
                }
                default -> {
                    a=i%8*PI/4;
                    r=1+u*9;
                    h=arriving?(1-t)*15+u*2:.2+10*t*random.nextDouble();
                }
            }
            Vec3 at=position().add(cos(a)*r,h,sin(a)*r);
            mote(i%5==0?sparks:i%2==0?ink:light,at,cos(a)*.035,.053,sin(a)*.035);
        }
    }
}
