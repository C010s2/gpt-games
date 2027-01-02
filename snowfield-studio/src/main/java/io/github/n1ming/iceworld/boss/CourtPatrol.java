package io.github.n1ming.iceworld.boss;

import io.github.n1ming.iceworld.wardens.Sentinel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Server-side idle steering for wide bodies and a hovering caster. No teleporting to waypoints. */
final class CourtPatrol {
    private record Pace(double radius, double speed, int rest, float turn, double arc) {}
    private static final Pace TROLL=new Pace(16,.115,37,4,0);
    private static final Pace EMPEROR=new Pace(18,.155,23,8,.12);
    private static final Pace GODDESS=new Pace(16,.157,6,6,.65);
    private static final Pace[] WARDENS={
        new Pace(8,.128,28,5,.14), new Pace(8,.087,36,4,0),
        new Pace(9,.114,18,6,.28), new Pace(9,.193,14,10,.16)
    };
    private final IceBoss boss;
    private Vec3 origin, goal;
    private int retry, deadline, lastStep=-100, blocked;
    private float heading;
    private double speed, bend;

    CourtPatrol(IceBoss boss) { this.boss=boss; }

    private Pace pace(){
        if(boss instanceof Sentinel s)return WARDENS[s.kind()];
        if(boss instanceof FrostTroll)return TROLL;
        if(boss instanceof SnowGoddess)return GODDESS;
        return EMPEROR;
    }

    void anchor(Vec3 at){origin=at;goal=null;}

    private void move(double x,double y,double z){
        boss.setDeltaMovement(x,y,z);
    }

    void step(double vertical){
        int now=boss.tickCount;
        var rand=boss.getRandom();
        var pace=pace();
        Vec3 center=boss.hallCenter();
        if(center==null)center=origin==null?boss.position():origin;
        if(lastStep!=now-1){
            // First frame after combat, summon, or an interrupted cast.
            goal=null;retry=now;speed=0;blocked=0;
            boss.getNavigation().stop();
        }
        lastStep=now;
        Vec3 here=boss.position();
        if(goal!=null && (now>deadline || goal.subtract(here).horizontalDistanceSqr()<.7)){
            goal=null;
            retry=now+3+rand.nextInt(pace.rest);
            heading=boss.getYRot()+rand.nextFloat()*100-50;
        }
        if(goal==null && now<retry){
            Vec3 look=here.add(Vec3.directionFromRotation(0,heading).scale(6)).add(0,boss.getEyeHeight(),0);
            boss.getLookControl().setLookAt(look.x,look.y,look.z,5,5);
            speed*=.61;
            Vec3 drift=Vec3.directionFromRotation(0,boss.getYRot()).scale(speed);
            move(drift.x,vertical,drift.z);
            return;
        }
        if(goal==null){
            double away=here.subtract(center).horizontalDistance();
            for(int i=0;i<6;i++){
                double angle=rand.nextDouble()*Math.PI*2;
                double r=pace.radius*(.36+rand.nextDouble()*.61);
                if(away>pace.radius+1)r*=.25;
                Vec3 candidate=center.add(Math.cos(angle)*r,0,Math.sin(angle)*r);
                Vec3 offset=candidate.subtract(here).multiply(1,0,1);
                if(offset.lengthSqr()<9 || !safe(offset.normalize()))continue;
                goal=candidate;
                deadline=now+Math.min(300,45+(int)(offset.length()/pace.speed*1.6));
                bend=pace.arc*(rand.nextBoolean()?1:-1);
                blocked=0;
                break;
            }
            if(goal==null){
                retry=now+9+rand.nextInt(8);
                heading=boss.getYRot()+80;
                move(0,vertical,0);
                return;
            }
        }
        Vec3 delta=goal.subtract(here).multiply(1,0,1);
        float yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z)+bend*Math.min(1,delta.length()/5));
        float facing=Mth.approachDegrees(boss.getYRot(),yaw,pace.turn);
        boss.setYRot(facing);
        boss.setYBodyRot(facing);
        boss.setYHeadRot(facing);
        Vec3 forward=Vec3.directionFromRotation(0,facing);
        double align=Math.max(0,Math.cos(Math.toRadians(Mth.wrapDegrees(yaw-facing))));
        speed+=.25*(pace.speed*align-speed);
        if(align>.25 && (boss.horizontalCollision || now%4==0 && !safe(forward))){
            speed=0;
            if(++blocked>=2 || !boss.horizontalCollision){
                goal=null;retry=now+2;blocked=0;
            }
        }else if(align>.25)blocked=0;
        move(forward.x*speed,vertical,forward.z*speed);
    }

    private boolean safe(Vec3 forward){
        var level=boss.level();
        var pos=boss.position();
        double edge=boss.getBbWidth()*.5+.95;
        Vec3 probe=pos.add(forward.scale(edge));
        var column=BlockPos.containing(probe);
        if(!level.hasChunkAt(column) || !level.getWorldBorder().isWithinBounds(column))return false;
        // Ignore the top of a snow layer. Full walls, open shafts, lava and powdered snow are avoided.
        var ahead=boss.getBoundingBox().move(forward.scale(.95)).deflate(.025);
        if(!level.noCollision(boss,ahead.move(0,.55,0)))return false;
        if(boss instanceof SnowGoddess)return true;
        var floor=level.clip(new ClipContext(probe.add(0,.61,0),probe.add(0,-1.23,0),
                ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,boss));
        if(floor.getType()!=HitResult.Type.BLOCK)return false;
        var state=level.getBlockState(floor.getBlockPos());
        return state.getFluidState().isEmpty() && !state.is(Blocks.MAGMA_BLOCK)
                && !state.is(Blocks.POWDER_SNOW) && !level.getBlockState(column).is(Blocks.POWDER_SNOW);
    }
}
