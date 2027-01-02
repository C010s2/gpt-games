package io.github.n1ming.iceworld.ecology;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;

import static io.github.n1ming.iceworld.ecology.Ecology.Species.*;

final class Alpine extends Animal {
    final Ecology.Species kind;
    Alpine(EntityType<Alpine> type, Level level, Ecology.Species k){
        super(type,level);
        kind=k;
        if(k.flies){
            moveControl=new FlyingMoveControl(this,30,true);
            navigation=new FlyingPathNavigation(this,level);
            navigation.setCanFloat(true);
            setNoGravity(true);
        }
        if(k.w>=1.2)getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT).setBaseValue(1.25f);
        if(level.isClientSide)return;
        goalSelector.addGoal(0,new FloatGoal(this));
        if(k.damage>0){
            targetSelector.addGoal(1,new HurtByTargetGoal(this){
                @Override public boolean canUse(){return !isBaby()&&super.canUse();}
            });
            if(k==EMBER_LYNX || k==RIME_BOAR)goalSelector.addGoal(1,new LeapAtTargetGoal(this,k==EMBER_LYNX?.5f:.28f));
            goalSelector.addGoal(2,new MeleeAttackGoal(this,k==GLACIER_RHINO?1.48:1.17,true));
        }else goalSelector.addGoal(2,new AvoidEntityGoal<>(this,Monster.class,7,1.15,1.46));
        goalSelector.addGoal(1,new PanicGoal(this,1.28){
            @Override public boolean canUse(){return (isBaby()||kind.damage==0||isOnFire())&&super.canUse();}
        });
        goalSelector.addGoal(3,new BreedGoal(this,1));
        goalSelector.addGoal(4,new TemptGoal(this,1.1,Ingredient.of(k.food),false));
        goalSelector.addGoal(5,new FollowKin());
        goalSelector.addGoal(6,k.flies?new WaterAvoidingRandomFlyingGoal(this,.95):new WaterAvoidingRandomStrollGoal(this,.92));
        goalSelector.addGoal(7,new LookAtPlayerGoal(this,Player.class,6));
        goalSelector.addGoal(8,new RandomLookAroundGoal(this));
    }

    // Keep young animals near their own kind even when several species share a pasture.
    private final class FollowKin extends Goal {
        private Alpine parent;
        private int remaining;
        FollowKin(){setFlags(EnumSet.of(Flag.MOVE));}
        @Override public boolean canUse(){
            if(!isBaby()||getRandom().nextInt(8)!=0)return false;
            double d=145;
            parent=null;
            for(Alpine other:level().getEntitiesOfClass(Alpine.class,getBoundingBox().inflate(11,5,11),
                    a->a.kind==kind&&!a.isBaby()&&a.isAlive())){
                double distance=distanceToSqr(other);
                if(distance<d){parent=other;d=distance;}
            }
            return parent!=null&&d>9;
        }
        @Override public boolean canContinueToUse(){
            return parent!=null&&parent.isAlive()&&isBaby()&&distanceToSqr(parent)>6&&distanceToSqr(parent)<196;
        }
        @Override public void start(){remaining=0;}
        @Override public void tick(){if(--remaining<=0){remaining=10;getNavigation().moveTo(parent,1.13);}}
        @Override public void stop(){parent=null;getNavigation().stop();}
    }

    @Override public boolean canMate(Animal other){return other.getType()==getType()&&super.canMate(other);}
    @Override public boolean canFreeze(){return false;}
    @Override public boolean isFood(ItemStack stack){return stack.is(kind.food);}
    @Override public Alpine getBreedOffspring(ServerLevel level,AgeableMob mate){return (Alpine)getType().create(level);}
    @Override public boolean causeFallDamage(float amount,float mult,DamageSource damage){
        return !kind.flies&&kind!=LANTERN_TOAD&&super.causeFallDamage(amount,mult,damage);
    }
    @Override public void setInLove(Player player){
        super.setInLove(player);
        if(player==null||!(level() instanceof ServerLevel l))return;
        switch(kind){
            case AMBER_BEE -> spawnAtLocation(Items.HONEYCOMB);
            case CRYSTAL_HUMMINGBIRD -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,400,1));
            case AURORA_SQUIRREL -> spawnAtLocation(random.nextInt(4)==0?Items.GLOW_BERRIES:Items.SWEET_BERRIES);
            case PLUM_FINCH -> {
                for(Player ally:l.getEntitiesOfClass(Player.class,getBoundingBox().inflate(6)))
                    if(!ally.isSpectator())ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION,100));
            }
            case CANDLE_MOLE -> {
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED,500));
                spawnAtLocation(Items.COAL);
            }
            case SNOW_MANTA -> player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,1200));
            case LANTERN_TOAD -> {
                player.removeEffect(MobEffects.POISON);
                player.addEffect(new MobEffectInstance(MobEffects.JUMP,600,1));
            }
            case FROST_ALPACA -> spawnAtLocation(new ItemStack(Items.LIGHT_BLUE_WOOL,2));
            default -> heal(8);
        }
        l.sendParticles(kind.flies?ParticleTypes.END_ROD:ParticleTypes.HAPPY_VILLAGER,getX(),getEyeY(),getZ(),12,.44,.32,.44,.03);
    }
    @Override public boolean hurt(DamageSource source,float amount){
        if(kind==CRYSTAL_TORTOISE&&source.is(DamageTypeTags.IS_PROJECTILE))amount*=.33f;
        return super.hurt(source,amount);
    }
    @Override public boolean doHurtTarget(Entity other){
        if(!hasLineOfSight(other)||!super.doHurtTarget(other))return false;
        if(other instanceof LivingEntity target){
            Vec3 dir=target.position().subtract(position()).multiply(1,0,1).normalize();
            switch(kind){
                case FROST_MAMMOTH -> target.knockback(1.8,-dir.x,-dir.z);
                case RIME_BOAR -> target.push(dir.x*.5,.37,dir.z*.5);
                case CRYSTAL_TORTOISE -> target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN,90),this);
                case EMBER_LYNX -> target.igniteForSeconds(3);
                case GLACIER_RHINO -> {
                    target.knockback(1.04,-dir.x,-dir.z);
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100),this);
                }
                case SENTINEL_ELK -> {
                    addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,70));
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING,100),this);
                }
                case POLAR_WALRUS -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,50,1),this);
                case SNOW_YETI -> target.push(dir.x*.32,.72,dir.z*.32);
                default -> {}
            }
            target.hurtMarked=true;
            if(level() instanceof ServerLevel l) l.sendParticles(kind==EMBER_LYNX?ParticleTypes.FLAME:ParticleTypes.SNOWFLAKE,
                target.getX(),target.getY(.55),target.getZ(),15,.3,.36,.3,.04);
        }
        return true;
    }
    @Override public void aiStep(){
        super.aiStep();
        if(kind==LANTERN_TOAD&&!level().isClientSide&&onGround()&&getNavigation().isInProgress()&&tickCount%14==0)
            getJumpControl().jump();
        if(level().isClientSide&&tickCount%13==0&&(kind==CANDLE_MOLE||kind==CRYSTAL_HUMMINGBIRD||kind==AMBER_BEE))
            level().addParticle(kind==CRYSTAL_HUMMINGBIRD?ParticleTypes.END_ROD:ParticleTypes.WAX_ON,
                getX(),getEyeY(),getZ(),0,.018,0);
    }
    @Override protected SoundEvent getAmbientSound(){return switch(kind){
        case AMBER_BEE -> SoundEvents.BEE_POLLINATE;
        case PLUM_FINCH,CRYSTAL_HUMMINGBIRD -> SoundEvents.PARROT_AMBIENT;
        case AURORA_SQUIRREL,CANDLE_MOLE -> SoundEvents.FOX_SNIFF;
        case SNOW_MANTA -> SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
        case LANTERN_TOAD -> SoundEvents.FROG_AMBIENT;
        case FROST_ALPACA -> SoundEvents.LLAMA_AMBIENT;
        case FROST_MAMMOTH,GLACIER_RHINO -> SoundEvents.RAVAGER_AMBIENT;
        case RIME_BOAR -> SoundEvents.PIG_AMBIENT;
        case CRYSTAL_TORTOISE -> SoundEvents.TURTLE_AMBIENT_LAND;
        case EMBER_LYNX -> SoundEvents.CAT_AMBIENT;
        case SENTINEL_ELK -> SoundEvents.HORSE_AMBIENT;
        default -> SoundEvents.POLAR_BEAR_AMBIENT;
    };}
    @Override protected SoundEvent getHurtSound(DamageSource s){return kind.flies?SoundEvents.PARROT_HURT:
        kind==CRYSTAL_TORTOISE?SoundEvents.AMETHYST_BLOCK_HIT:kind.hp>=36?SoundEvents.POLAR_BEAR_HURT:SoundEvents.FOX_HURT;}
    @Override protected SoundEvent getDeathSound(){return kind.flies?SoundEvents.PARROT_DEATH:
        kind.hp>=36?SoundEvents.POLAR_BEAR_DEATH:SoundEvents.FOX_DEATH;}
}
