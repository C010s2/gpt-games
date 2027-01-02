package io.github.n1ming.iceworld.wild;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

abstract class Predators extends Monster {
    Predators(EntityType<? extends Predators> type, Level level) {
        super(type, level);
        xpReward = 6;
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override public boolean canFreeze() { return false; }

    static final class Hound extends Predators {
        Hound(EntityType<? extends Hound> type, Level level) { super(type, level); }

        @Override protected void registerGoals() {
            super.registerGoals();
            goalSelector.addGoal(1, new LeapAtTargetGoal(this, .42f));
            goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.16, false));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, .95));
        }

        @Override public boolean doHurtTarget(Entity target) {
            if (!super.doHurtTarget(target)) return false;
            if (target instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50));
                if (living.canFreeze()) living.setTicksFrozen(Math.min(living.getTicksFrozen() + 75,
                        living.getTicksRequiredToFreeze() + 40));
            }
            return true;
        }

        @Override protected SoundEvent getAmbientSound() { return SoundEvents.WOLF_GROWL; }
        @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.WOLF_HURT; }
        @Override protected SoundEvent getDeathSound() { return SoundEvents.WOLF_DEATH; }
    }

    static final class Wraith extends Predators implements RangedAttackMob {
        private static final double RADIUS = 2.4;
        private Vec3 mark;
        private int remaining;

        Wraith(EntityType<? extends Wraith> type, Level level) {
            super(type, level);
            moveControl = new FlyingMoveControl(this, 24, true);
            setNoGravity(true);
        }

        @Override protected PathNavigation createNavigation(Level level) {
            return new FlyingPathNavigation(this, level);
        }

        @Override protected void registerGoals() {
            super.registerGoals();
            goalSelector.addGoal(1, new RangedAttackGoal(this, 1.15, 64, 15));
            goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, .85));
        }

        @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
        @Override protected SoundEvent getAmbientSound() { return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM; }
        @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ALLAY_HURT; }
        @Override protected SoundEvent getDeathSound() { return SoundEvents.ALLAY_DEATH; }

        @Override public void performRangedAttack(LivingEntity target, float distanceFactor) {
            // Lock the location once. A player can dodge the burst during the warning.
            mark = target.position();
            remaining = 24;
            playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.2f, .6f);
        }

        @Override public void aiStep() {
            super.aiStep();
            if (level().isClientSide) {
                if (tickCount % 3 == 0)
                    level().addParticle(ParticleTypes.END_ROD, getRandomX(.55), getY(.25), getRandomZ(.55), 0, -.025, 0);
                return;
            }
            if (mark == null || !(level() instanceof ServerLevel world) || !isAlive()) return;
            if (--remaining > 0) {
                if (remaining % 4 == 0) {
                    for (int i = 0; i < 12; i++) {
                        double angle = Math.PI * i / 6 + remaining * .07;
                        world.sendParticles(ParticleTypes.END_ROD, mark.x + RADIUS * Math.cos(angle), mark.y + .18,
                                mark.z + RADIUS * Math.sin(angle), 1, 0, 0, 0, .008);
                    }
                }
                return;
            }
            world.sendParticles(ParticleTypes.SNOWFLAKE, mark.x, mark.y + .7, mark.z, 55, 1.15, .6, 1.15, .13);
            world.playSound(null, mark.x, mark.y, mark.z, SoundEvents.GLASS_BREAK, getSoundSource(), 1.2f, .7f);
            for (Player player : world.getEntitiesOfClass(Player.class, new AABB(mark, mark).inflate(RADIUS, 2, RADIUS))) {
                if (player.isCreative() || player.isSpectator() || !hasLineOfSight(player)) continue;
                if (player.position().subtract(mark).horizontalDistanceSqr() <= RADIUS * RADIUS
                        && player.hurt(damageSources().indirectMagic(this, this), 4)) {
                    player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60));
                }
            }
            mark = null;
        }
    }
}
