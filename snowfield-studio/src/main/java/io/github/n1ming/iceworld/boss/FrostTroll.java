package io.github.n1ming.iceworld.boss;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class FrostTroll extends IceBoss {
    private int recovery = 12;
    private int windup;
    private int swingRecovery;
    private int attacks;
    private LivingEntity marked;
    private Vec3 aim = Vec3.ZERO;

    private static final EntityDataAccessor<CompoundTag> ARTS =
        SynchedEntityData.defineId(FrostTroll.class,EntityDataSerializers.COMPOUND_TAG);
    private final BattleTrace arts=new BattleTrace(this,ARTS);
    public BattleTrace arts(){return arts;}
    @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder){
        super.defineSynchedData(builder);
        builder.define(ARTS,new CompoundTag());
    }
    public FrostTroll(EntityType<? extends FrostTroll> type, Level level) {
        super(type, level, 160, true);
        getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT).setBaseValue(2.5f);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if(windup>0){
            if (action()==CAST && marked!=null)face(marked);
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            pose(IDLE);
            windup = 0;
            swingRecovery = 0;
            patrol(getDeltaMovement().y);
            return;
        }
        face(target);
        Vec3 delta = target.position().subtract(position()).multiply(1, 0, 1);
        double distance = delta.length();
        if (distance > 8) {
            // A 9-wide mob cannot use standard door-width ground navigation.
            Vec3 velocity = delta.normalize().scale(0.235);
            setDeltaMovement(velocity.x, getDeltaMovement().y, velocity.z);
        }
        if (recovery > 0 && --recovery > 0) return;
        pose(IDLE);
        if (!hasLineOfSight(target)) return;
        if(distance>13 || Math.abs(target.getY()-getY())>7)invokeStrike(2,target);
        else invokeStrike(++attacks%3==0 || distance<5?0:1,target);
    }

    public boolean invokeStrike(int index,LivingEntity target){
        if(level().isClientSide || !isAlive() || inArrival() || windup>0 || target==null ||
                target.level()!=level() || index<0 || index>2)return false;
        marked=target;
        aim=target.position().subtract(position()).multiply(1,0,1).normalize();
        if(aim.lengthSqr()<.01)aim=new Vec3(0,0,1);
        setDeltaMovement(0,getDeltaMovement().y,0);
        if(index==2){
            pose(CAST);
            windup=22;
            arts.begin(BattleTrace.Kind.BOULDER,position(),aim);
            playSound(SoundEvents.STONE_BREAK,3.5f,.55f);
        }else if(index==0){
            pose(SLAM);
            windup=30;
            arts.begin(BattleTrace.Kind.QUAKE,position(),aim);
            playSound(SoundEvents.RAVAGER_ROAR,3.5f,.6f);
        }else{
            pose(STRIKE);
            windup=16;
            arts.begin(BattleTrace.Kind.SWEEP,position(),aim);
            playSound(SoundEvents.RAVAGER_ATTACK,3,.55f);
        }
        return true;
    }

    @Override public void tick(){
        if(!level().isClientSide && isAlive()){
            if(swingRecovery>0 && --swingRecovery==0 && windup==0)pose(IDLE);
            if(windup>0){
                if(--windup==0){
                    release(marked);
                    marked=null;
                }
            }
        }
        super.tick();
        arts.step();
    }

    private void release(LivingEntity target) {
        swing(InteractionHand.MAIN_HAND);
        if (action() == CAST) {
            if(target!=null && isAlive() && target.isAlive() && target.level()==level())FrostOrb.fire(this, target, true);
            recovery = 34;
        } else if (action() == SLAM) {
            playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 4, 0.65f);
            flurry(position(), 7.5, 0.8, 160);
            // Damage follows the expanding rim in BattleTrace, not the whole disk at once.
            recovery = 38;
        } else {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 4, 0.55f);
            for (var player : nearby(position(), 13, 7)) {
                Vec3 direction = player.position().subtract(position()).multiply(1, 0, 1).normalize();
                if (direction.dot(aim) >= 0.30) hit(player, 12, 40, 0.85, 0.28);
            }
            recovery = 21;
        }
        // Keep the wind-up pose active through the actual swing.
        swingRecovery = 6;
    }

    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RAVAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
}
