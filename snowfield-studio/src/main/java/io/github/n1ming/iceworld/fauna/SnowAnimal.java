package io.github.n1ming.iceworld.fauna;

import io.github.n1ming.iceworld.fauna.Fauna.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.IShearable;

import java.util.List;

abstract class SnowAnimal extends Animal {
    SnowAnimal(EntityType<? extends SnowAnimal> type, Level level) { super(type, level); }

    // The kind is needed during the vanilla Mob constructor. Distinct subclasses also
    // keep herd alarm calls, parent-following and breeding within each species.
    abstract Kind kind();

    @Override protected void registerGoals() {
        goalSelector.addGoal(0,new FloatGoal(this));
        if (kind().attack > 0) {
            HurtByTargetGoal respond = new HurtByTargetGoal(this);
            if (kind() == Kind.WINTER_WOLF || kind() == Kind.MUSK_OX) respond.setAlertOthers();
            targetSelector.addGoal(1,respond);
            if (kind() == Kind.WINTER_WOLF) {
                // Attack small roaming monsters, never aggro a boss for a nearby player.
                targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this, Monster.class, true,
                        mob -> !isBaby() && mob.getMaxHealth() <= 32 && mob.distanceToSqr(this) < 100));
            }
            if (kind() == Kind.SNOW_LEOPARD) goalSelector.addGoal(1,new LeapAtTargetGoal(this,.53f));
            goalSelector.addGoal(2,new MeleeAttackGoal(this,1.25,true) {
                @Override public boolean canUse() { return !isBaby() && super.canUse(); }
            });
            goalSelector.addGoal(1,new PanicGoal(this,1.45) {
                @Override public boolean canUse() { return isBaby() && super.canUse(); }
            });
        } else {
            goalSelector.addGoal(1,new PanicGoal(this,1.5));
            goalSelector.addGoal(2,new AvoidEntityGoal<>(this,Monster.class,8,1.15,1.45));
        }
        goalSelector.addGoal(3,new BreedGoal(this,1.0));
        goalSelector.addGoal(4,new TemptGoal(this,1.12,Ingredient.of(kind().food),false));
        goalSelector.addGoal(5,new FollowParentGoal(this,1.13));
        goalSelector.addGoal(6,kind() == Kind.AURORA_CRANE ? new WaterAvoidingRandomFlyingGoal(this,.9)
                : new WaterAvoidingRandomStrollGoal(this,.9));
        goalSelector.addGoal(7,new LookAtPlayerGoal(this,Player.class,6));
        goalSelector.addGoal(8,new RandomLookAroundGoal(this));
    }

    @Override public boolean canFreeze() { return false; }
    @Override public boolean isFood(ItemStack stack) { return stack.is(kind().food); }
    @Override public SnowAnimal getBreedOffspring(ServerLevel level, AgeableMob mate) {
        return Fauna.TYPES.get(kind()).get().create(level);
    }
    @Override protected SoundEvent getAmbientSound() { return kind().ambient; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return kind().hurt; }
    @Override protected SoundEvent getDeathSound() { return kind().death; }

    // Only award the gift when a ready adult actually accepts a breeding item.
    @Override public void setInLove(Player player) {
        super.setInLove(player);
        if (player == null || !(level() instanceof ServerLevel level)) return;
        switch (kind()) {
            case SNOWSHOE_HARE -> player.addEffect(new MobEffectInstance(MobEffects.JUMP,600));
            case MOON_FOX -> spawnAtLocation(random.nextBoolean() ? Items.RABBIT_HIDE : Items.FEATHER);
            case CROWN_PENGUIN -> player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,1200));
            case SNOW_LEOPARD, WINTER_WOLF, MUSK_OX -> heal(8);
            case DAWN_BEAR -> {
                heal(12);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,160));
            }
            case AURORA_CRANE -> player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,900));
            case ICE_SEAL -> player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE,600));
            case PINE_MARTEN -> spawnAtLocation(random.nextBoolean() ? Items.SWEET_BERRIES : Items.SPRUCE_SAPLING);
            case QUARTZ_IBEX -> player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED,900));
            case CLOUD_RAM -> ((Ram)this).regrow();
        }
        level.sendParticles(ParticleTypes.SNOWFLAKE,getX(),getEyeY(),getZ(),12,.33,.25,.33,.035);
    }

    static final class Hare extends SnowAnimal {
        Hare(EntityType<SnowAnimal> type, Level level) { super(type,level); }
        @Override Kind kind() { return Kind.SNOWSHOE_HARE; }
        @Override public void aiStep() {
            super.aiStep();
            if (!level().isClientSide && tickCount%12 == 0 && onGround()
                    && !getNavigation().isDone() && !isInWater()) {
                jumpFromGround();
                playSound(SoundEvents.RABBIT_JUMP,.3f,1.15f);
            }
        }
    }

    static final class Fox extends SnowAnimal {
        Fox(EntityType<SnowAnimal> type, Level level) { super(type,level); }
        @Override Kind kind() { return Kind.MOON_FOX; }
        @Override public void aiStep() {
            super.aiStep();
            if (level().isClientSide && level().isNight() && tickCount%12 == 0)
                level().addParticle(ParticleTypes.END_ROD,getRandomX(.8),getY(.6),getRandomZ(.8),0,.01,0);
        }
    }

    static final class Penguin extends SnowAnimal {
        Penguin(EntityType<SnowAnimal> type, Level level) { super(type,level); }
        @Override Kind kind() { return Kind.CROWN_PENGUIN; }
        @Override public int getMaxAirSupply() { return 1200; }
        @Override protected float getWaterSlowDown() { return .96f; }
    }

    static final class Leopard extends SnowAnimal {
        Leopard(EntityType<SnowAnimal> type, Level level) { super(type,level); }
        @Override Kind kind() { return Kind.SNOW_LEOPARD; }
        @Override public boolean doHurtTarget(Entity victim) {
            if (!super.doHurtTarget(victim)) return false;
            if (victim instanceof LivingEntity living)
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,38),this);
            return true;
        }
    }

    static final class Wolf extends SnowAnimal {
        Wolf(EntityType<SnowAnimal> type, Level level) { super(type,level); }
        @Override Kind kind() { return Kind.WINTER_WOLF; }
        @Override public void setTarget(LivingEntity next) {
            boolean howl = next != null && getTarget() == null;
            super.setTarget(next);
            if (howl && getTarget() != null) playSound(SoundEvents.WOLF_HOWL,.75f,1.15f);
        }
    }

    static final class Ox extends SnowAnimal {
        Ox(EntityType<SnowAnimal> type, Level level) { super(type,level); }
        @Override Kind kind() { return Kind.MUSK_OX; }
    }

    static final class Ram extends SnowAnimal implements IShearable {
        private static final EntityDataAccessor<Boolean> BARE = SynchedEntityData.defineId(Ram.class,EntityDataSerializers.BOOLEAN);
        private int remaining;
        Ram(EntityType<SnowAnimal> type, Level level) { super(type,level); }
        @Override Kind kind() { return Kind.CLOUD_RAM; }
        @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(BARE,false);
        }
        boolean bare() { return entityData.get(BARE); }
        void regrow() {
            remaining = 0;
            entityData.set(BARE,false);
        }
        @Override public void aiStep() {
            super.aiStep();
            if (!level().isClientSide && remaining > 0 && --remaining == 0) regrow();
        }
        @Override public boolean isShearable(Player player, ItemStack item, Level level, BlockPos pos) {
            return isAlive() && !isBaby() && !bare();
        }
        @Override public List<ItemStack> onSheared(Player player, ItemStack item, Level level, BlockPos pos) {
            if (level.isClientSide || !isShearable(player,item,level,pos)) return List.of();
            entityData.set(BARE,true);
            remaining=2400;
            playSound(SoundEvents.SHEEP_SHEAR,1,1);
            return List.of(new ItemStack(Items.WHITE_WOOL,1+random.nextInt(3)),new ItemStack(Items.LIGHT_BLUE_WOOL));
        }
        @Override public void addAdditionalSaveData(CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            tag.putInt("FleeceRegrowth",remaining);
        }
        @Override public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            remaining = Math.max(0,tag.getInt("FleeceRegrowth"));
            entityData.set(BARE,remaining > 0);
        }
    }

    static final class Bear extends SnowAnimal {
        Bear(EntityType<SnowAnimal> type, Level level) { super(type,level); }
        @Override Kind kind() { return Kind.DAWN_BEAR; }
        @Override public boolean doHurtTarget(Entity victim) {
            playSound(SoundEvents.POLAR_BEAR_WARNING,1,.84f);
            return super.doHurtTarget(victim);
        }
    }

    static final class Crane extends SnowAnimal {
        Crane(EntityType<SnowAnimal> type, Level level) {
            super(type,level);
            moveControl = new FlyingMoveControl(this,26,false);
        }
        @Override Kind kind() { return Kind.AURORA_CRANE; }
        @Override protected PathNavigation createNavigation(Level level) {
            FlyingPathNavigation path = new FlyingPathNavigation(this,level);
            path.setCanFloat(true);
            path.setCanPassDoors(true);
            return path;
        }
        @Override public void aiStep() {
            super.aiStep();
            if (!onGround() && getDeltaMovement().y < 0) setDeltaMovement(getDeltaMovement().multiply(1,.62,1));
            if (level().isClientSide && !onGround() && tickCount%7 == 0)
                level().addParticle(ParticleTypes.GLOW,getRandomX(1.6),getY(.60),getRandomZ(.65),0,0,0);
        }
        @Override public boolean causeFallDamage(float distance,float multiplier,DamageSource source) { return false; }
    }

    static final class Seal extends SnowAnimal {
        Seal(EntityType<SnowAnimal> type, Level level) { super(type,level); }
        @Override Kind kind() { return Kind.ICE_SEAL; }
        @Override public int getMaxAirSupply() { return 2400; }
        @Override protected float getWaterSlowDown() { return .97f; }
    }

    static final class Marten extends SnowAnimal {
        Marten(EntityType<SnowAnimal> type, Level level) {
            super(type,level);
            getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT).setBaseValue(1.25f);
        }
        @Override Kind kind() { return Kind.PINE_MARTEN; }
    }

    static final class Ibex extends SnowAnimal {
        Ibex(EntityType<SnowAnimal> type, Level level) {
            super(type,level);
            getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT).setBaseValue(2.0f);
        }
        @Override Kind kind() { return Kind.QUARTZ_IBEX; }
        @Override protected int calculateFallDamage(float distance,float multiplier) {
            return Math.max(0,super.calculateFallDamage(distance,multiplier)-9);
        }
    }
}
