package io.github.n1ming.iceworld.wild;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

/** The four herd species share husbandry goals, but only a yak will fight back. */
abstract class Herd extends Animal {
    Herd(EntityType<? extends Herd> type, Level level) {
        super(type, level);
    }

    abstract Item food();

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        if (this instanceof Yak) {
            targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
            goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.35, true) {
                @Override public boolean canUse() { return !isBaby() && super.canUse(); }
            });
        } else {
            goalSelector.addGoal(1, new PanicGoal(this, 1.6));
            goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Monster.class, 8, 1.25, 1.55));
        }
        goalSelector.addGoal(3, new BreedGoal(this, 1.0));
        goalSelector.addGoal(4, new TemptGoal(this, 1.1, Ingredient.of(food()), false));
        goalSelector.addGoal(5, new FollowParentGoal(this, 1.15));
        goalSelector.addGoal(6, this instanceof Owl ? new WaterAvoidingRandomFlyingGoal(this, 1.0)
                : new WaterAvoidingRandomStrollGoal(this, .85));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override public boolean canFreeze() { return false; }
    @Override public boolean isFood(ItemStack stack) { return stack.is(food()); }

    @Override public Herd getBreedOffspring(ServerLevel level, AgeableMob other) {
        return (Herd)getType().create(level);
    }

    static final class Stag extends Herd {
        Stag(EntityType<? extends Stag> type, Level level) { super(type, level); }
        @Override Item food() { return Items.APPLE; }
        @Override protected SoundEvent getAmbientSound() { return SoundEvents.HORSE_BREATHE; }
        @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.GOAT_HURT; }
        @Override protected SoundEvent getDeathSound() { return SoundEvents.GOAT_DEATH; }

        @Override public void setInLove(Player player) {
            super.setInLove(player);
            if (player != null && level() instanceof ServerLevel level) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 900));
                level.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getEyeY(), getZ(), 12, .45, .25, .45, .025);
            }
        }
    }

    static final class Marmot extends Herd {
        Marmot(EntityType<? extends Marmot> type, Level level) { super(type, level); }
        @Override Item food() { return Items.SWEET_BERRIES; }
        @Override protected SoundEvent getAmbientSound() { return SoundEvents.RABBIT_AMBIENT; }
        @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RABBIT_HURT; }
        @Override protected SoundEvent getDeathSound() { return SoundEvents.RABBIT_DEATH; }

        @Override public void setInLove(Player player) {
            super.setInLove(player);
            if (player != null && level() instanceof ServerLevel level && onGround()) {
                level.sendParticles(ParticleTypes.ITEM_SNOWBALL, getX(), getY() + .12, getZ(), 10, .26, .05, .26, .075);
                playSound(SoundEvents.SNOW_BREAK, .8f, 1.3f);
                spawnAtLocation(random.nextInt(4) == 0 ? Items.AMETHYST_SHARD : Items.IRON_NUGGET);
            }
        }
    }

    static final class Owl extends Herd {
        Owl(EntityType<? extends Owl> type, Level level) {
            super(type, level);
            moveControl = new FlyingMoveControl(this, 25, false);
        }

        @Override protected PathNavigation createNavigation(Level level) {
            FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
            nav.setCanOpenDoors(false);
            nav.setCanPassDoors(true);
            nav.setCanFloat(true);
            return nav;
        }

        @Override public void aiStep() {
            super.aiStep();
            if (!onGround() && getDeltaMovement().y < 0) {
                setDeltaMovement(getDeltaMovement().multiply(1, .65, 1));
            }
            if (level().isClientSide && tickCount % 8 == 0) {
                level().addParticle(ParticleTypes.WAX_ON, getRandomX(.85), getY(.7), getRandomZ(.85), 0, .025, 0);
            }
        }

        @Override public void setInLove(Player player) {
            super.setInLove(player);
            if (player != null && !level().isClientSide) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1800));
            }
        }

        @Override Item food() { return Items.COD; }
        @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
        @Override protected SoundEvent getAmbientSound() { return SoundEvents.PARROT_AMBIENT; }
        @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.PARROT_HURT; }
        @Override protected SoundEvent getDeathSound() { return SoundEvents.PARROT_DEATH; }
    }

    static final class Yak extends Herd {
        Yak(EntityType<? extends Yak> type, Level level) { super(type, level); }
        @Override Item food() { return Items.WHEAT; }
        @Override protected SoundEvent getAmbientSound() { return SoundEvents.COW_AMBIENT; }
        @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.COW_HURT; }
        @Override protected SoundEvent getDeathSound() { return SoundEvents.COW_DEATH; }

        @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!isBaby() && stack.is(Items.BUCKET)) {
                player.playSound(SoundEvents.COW_MILK, 1.0f, .8f);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.MILK_BUCKET)));
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            return super.mobInteract(player, hand);
        }
    }
}
