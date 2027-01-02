package io.github.n1ming.iceworld.ecology;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;

import static io.github.n1ming.iceworld.ecology.Ecology.Species.*;

final class Nightmare extends Monster implements RangedAttackMob {
    final Ecology.Species kind;
    private Vec3 seal;
    private int delay;

    Nightmare(EntityType<Nightmare> type,Level level,Ecology.Species k){
        super(type,level);
        kind=k;
        xpReward=4+k.hp/10;
        getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT).setBaseValue(1.12f);
        if(k.flies){
            moveControl=new FlyingMoveControl(this,28,true);
            navigation=new FlyingPathNavigation(this,level);
            navigation.setCanFloat(true);
            setNoGravity(true);
        }
        if(level.isClientSide)return;
        goalSelector.addGoal(0,new FloatGoal(this));
        if(k==SHARD_SPIDER)goalSelector.addGoal(1,new LeapAtTargetGoal(this,.43f));
        if(k.flies||k==POLAR_WITCH){
            goalSelector.addGoal(2,new RangedAttackGoal(this,1.05,k==POLAR_WITCH?90:k==VOID_RAY?62:48,k==VOID_RAY?11:17){
                @Override public void start(){super.start();setAggressive(true);}
                @Override public void stop(){super.stop();setAggressive(false);}
            });
        }else goalSelector.addGoal(2,new MeleeAttackGoal(this,1.15,false));
        if(k!=CROWN_MIMIC){
            goalSelector.addGoal(5,k.flies?new WaterAvoidingRandomFlyingGoal(this,.81):new WaterAvoidingRandomStrollGoal(this,.9));
            goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,7));
            goalSelector.addGoal(7,new RandomLookAroundGoal(this));
        }
        targetSelector.addGoal(1,new HurtByTargetGoal(this,Nightmare.class));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,5,true,false,
            target->kind!=CROWN_MIMIC||distanceToSqr(target)<25));
    }
    @Override public boolean canFreeze(){return false;}
    @Override public boolean causeFallDamage(float amount,float mult,DamageSource damage){
        return !kind.flies&&super.causeFallDamage(amount,mult,damage);
    }
    @Override public boolean doHurtTarget(Entity other){
        if(!hasLineOfSight(other)||!super.doHurtTarget(other))return false;
        if(other instanceof LivingEntity target&&level() instanceof ServerLevel l){
            var effect=ParticleTypes.CRIT;
            switch(kind){
                case FROST_REAPER -> {heal(3);effect=ParticleTypes.SOUL;}
                case SHARD_SPIDER -> {target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,24,5),this);effect=ParticleTypes.SNOWFLAKE;}
                case HAIL_SCORPION -> {target.addEffect(new MobEffectInstance(MobEffects.POISON,85),this);effect=ParticleTypes.WITCH;}
                case CROWN_MIMIC -> {target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,110),this);effect=ParticleTypes.WAX_ON;}
                case BLIND_WORM -> {
                    target.push(0,.58,0);
                    target.hurtMarked=true;
                    effect=ParticleTypes.SONIC_BOOM;
                    playSound(SoundEvents.WARDEN_SONIC_BOOM,.45f,1.5f);
                }
                default -> {}
            }
            l.sendParticles(effect,target.getX(),target.getY(.55),target.getZ(),kind==BLIND_WORM?1:12,.28,.3,.28,.03);
        }
        return true;
    }
    @Override public void performRangedAttack(LivingEntity target,float power){
        if(!(level() instanceof ServerLevel l)||!hasLineOfSight(target))return;
        swing(InteractionHand.MAIN_HAND);
        Vec3 origin=getEyePosition(), delta=target.getBoundingBox().getCenter().subtract(origin);
        switch(kind){
            case RIFT_WYVERN -> {
                Vec3 side=delta.cross(new Vec3(0,1,0)).normalize().scale(.5);
                for(int s:new int[]{-1,1}){
                    Arrow arrow=new Arrow(l,this,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW),null);
                    arrow.setPos(origin.add(side.scale(s)));
                    arrow.setBaseDamage(2.8);
                    arrow.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,75,1));
                    arrow.pickup=AbstractArrow.Pickup.DISALLOWED;
                    arrow.shoot(delta.x-side.x*s*.6,delta.y+delta.length()*.13,delta.z-side.z*s*.6,1.65f,1.2f);
                    l.addFreshEntity(arrow);
                }
                playSound(SoundEvents.TRIDENT_THROW.value(),.7f,1.6f);
            }
            case VOID_RAY -> {
                for(int i=0;i<25;i++){
                    Vec3 p=origin.add(delta.scale(i/25.));
                    l.sendParticles(ParticleTypes.REVERSE_PORTAL,p.x,p.y,p.z,2,.06,.06,.06,.02);
                }
                if(target.hurt(damageSources().indirectMagic(this,this),kind.damage)){
                    Vec3 pull=delta.normalize().scale(-.59);
                    target.push(pull.x,.18,pull.z);
                    target.hurtMarked=true;
                    target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,36),this);
                }
                playSound(SoundEvents.ENDERMAN_TELEPORT,.7f,.8f);
            }
            case POLAR_WITCH -> {
                seal=target.position().add(0,.15,0);
                delay=28;
                playSound(SoundEvents.EVOKER_PREPARE_ATTACK,.6f,1.4f);
            }
            default -> {}
        }
    }
    @Override public void aiStep(){
        super.aiStep();
        if(!(level() instanceof ServerLevel l)||delay<=0||!isAlive())return;
        if(--delay%4==0){
            for(int i=0;i<24;i++){
                double a=i*Math.PI/12+delay*.05;
                l.sendParticles(ParticleTypes.END_ROD,seal.x+Math.cos(a)*2.6,seal.y,seal.z+Math.sin(a)*2.6,1,0,.1,0,.01);
            }
        }
        if(delay!=0)return;
        l.sendParticles(ParticleTypes.SNOWFLAKE,seal.x,seal.y+.72,seal.z,64,1,.8,1,.12);
        l.playSound(null,seal.x,seal.y,seal.z,SoundEvents.GLASS_BREAK,SoundSource.HOSTILE,1,.7f);
        for(Player p:l.getEntitiesOfClass(Player.class,new AABB(seal,seal).inflate(2.6,2,2.6))){
            if(p.position().distanceToSqr(seal)<6.76&&hasLineOfSight(p)&&p.hurt(damageSources().indirectMagic(this,this),kind.damage))
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80,1),this);
        }
        seal=null;
    }
    @Override protected SoundEvent getAmbientSound(){return switch(kind){
        case POLAR_WITCH -> SoundEvents.WITCH_AMBIENT;
        case FROST_REAPER -> SoundEvents.STRAY_AMBIENT;
        case HAIL_SCORPION,SHARD_SPIDER -> SoundEvents.SPIDER_AMBIENT;
        case CROWN_MIMIC -> null;
        case BLIND_WORM -> SoundEvents.WARDEN_AMBIENT;
        default -> SoundEvents.PHANTOM_AMBIENT;
    };}
    @Override protected SoundEvent getHurtSound(DamageSource s){return switch(kind){
        case POLAR_WITCH -> SoundEvents.WITCH_HURT;
        case FROST_REAPER -> SoundEvents.STRAY_HURT;
        case HAIL_SCORPION,SHARD_SPIDER -> SoundEvents.SPIDER_HURT;
        case CROWN_MIMIC -> SoundEvents.CHEST_OPEN;
        case BLIND_WORM -> SoundEvents.WARDEN_HURT;
        default -> SoundEvents.PHANTOM_HURT;
    };}
    @Override protected SoundEvent getDeathSound(){return kind==CROWN_MIMIC?SoundEvents.CHEST_CLOSE:
        kind.flies?SoundEvents.PHANTOM_DEATH:SoundEvents.STRAY_DEATH;}
}
