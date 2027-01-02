package io.github.n1ming.iceworld.fiends;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static io.github.n1ming.iceworld.fiends.Fiends.Kind;
import static io.github.n1ming.iceworld.fiends.Fiends.Kind.*;

public final class CourtFiend extends Monster implements RangedAttackMob {
    public final Kind kind;
    private Vec3 mark;
    private int castTicks;
    private int dashTicks;

    CourtFiend(EntityType<? extends CourtFiend> type, Level world, Kind kind) {
        super(type, world);
        this.kind = kind;
        xpReward = 3 + kind.health / 9;
        getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT).setBaseValue(kind.width > 1 ? 1.15f : 1f);
        // Mob invokes registerGoals before this constructor receives the species.
        if (kind.flies) {
            moveControl = new FlyingMoveControl(this, 28, true);
            FlyingPathNavigation nav = new FlyingPathNavigation(this, world);
            nav.setCanPassDoors(true);
            nav.setCanFloat(true);
            navigation = nav;
            setNoGravity(true);
        }
        if (world.isClientSide) return;
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MoveTowardsRestrictionGoal(this, 1.1));
        if (kind == SHALE_MAW) goalSelector.addGoal(2, new LeapAtTargetGoal(this, .47f));
        if (kind.interval > 0) {
            goalSelector.addGoal(3, new RangedAttackGoal(this, 1.08, kind.interval, kind.range) {
                @Override public void start() { super.start(); setAggressive(true); }
                @Override public void stop() { super.stop(); setAggressive(false); }
            });
        } else {
            goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.11, false) {
                @Override protected boolean canPerformAttack(LivingEntity target) {
                    return kind==GILT_HALBERDIER ? isTimeToAttack() && mob.distanceToSqr(target)<=9 && mob.getSensing().hasLineOfSight(target) : super.canPerformAttack(target);
                }


            });
        }
        goalSelector.addGoal(5, kind.flies ? new WaterAvoidingRandomFlyingGoal(this, .88)
                : new WaterAvoidingRandomStrollGoal(this, .79));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 7));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, CourtFiend.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override public boolean canFreeze() { return false; }
    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource damage) {
        return !kind.flies && super.causeFallDamage(distance, multiplier, damage);
    }

    @Override public boolean hurt(DamageSource source, float damage) {
        if (kind == BASALT_KEEPER && source.is(DamageTypeTags.IS_PROJECTILE)) damage *= .55f;
        boolean hit = super.hurt(source, damage);
        if (hit && !level().isClientSide && kind == FISSURE_BEETLE
                && source.getDirectEntity() instanceof Player player && !source.is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS)) {
            player.hurt(damageSources().thorns(this), 1f);
        }
        return hit;
    }

    @Override public boolean doHurtTarget(Entity target) {
        if (!hasLineOfSight(target) || !super.doHurtTarget(target)) return false;
        if (target instanceof LivingEntity victim) {
            switch (kind) {
                case BASALT_KEEPER -> {
                    victim.push(0, .43, 0);
                    victim.hurtMarked = true;
                    playSound(SoundEvents.IRON_GOLEM_ATTACK, .9f, .78f);
                }
                case SHALE_MAW -> {
                    heal(2);
                    playSound(SoundEvents.RAVAGER_ATTACK, .75f, 1.4f);
                }
                case FISSURE_BEETLE -> victim.addEffect(new MobEffectInstance(MobEffects.POISON, 49), this);
                case GILT_HALBERDIER -> {
                    victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 52), this);
                    playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, .78f);
                }
                case MIRROR_BLADE -> {
                    Vec3 bounce = position().subtract(victim.position()).multiply(1, 0, 1).normalize();
                    setDeltaMovement(bounce.scale(.68).add(0, .12, 0));
                }
                case CLOCKWORK_CRAB -> {
                    victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 32, 1), this);
                    playSound(SoundEvents.IRON_TRAPDOOR_CLOSE, .66f, 1.32f);
                }
                case SERAPH_GUARD -> {
                    victim.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 23), this);
                    victim.addEffect(new MobEffectInstance(MobEffects.GLOWING, 76), this);
                }
                default -> {}
            }
        }
        return true;
    }

    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = getTarget();
        if (dashTicks > 0) --dashTicks;
        if (kind == MIRROR_BLADE && dashTicks == 0 && target != null && isWithinRestriction()
                && distanceToSqr(target) > 6 && distanceToSqr(target) < 64 && hasLineOfSight(target)) {
            Vec3 aim = target.getBoundingBox().getCenter().subtract(getBoundingBox().getCenter());
            setDeltaMovement(aim.normalize().scale(1.22));
            playSound(SoundEvents.TRIDENT_THROW.value(), .64f, 1.35f);
            dashTicks = 43;
        }
        if (mark == null) return;
        ServerLevel server = (ServerLevel)level();
        double radius = kind == SLAG_SHAMAN ? 2.3 : 1.7;
        ParticleOptions dust = kind == SLAG_SHAMAN ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.END_ROD;
        if (castTicks % 4 == 0) {
            for (int i = 0; i < 12; i++) {
                double angle = i * Math.PI / 6 + castTicks * .08;
                server.sendParticles(dust, mark.x + Math.cos(angle) * radius, mark.y + .18, mark.z + Math.sin(angle) * radius,
                        1, .025, .035, .025, 0);
            }
        }
        if (--castTicks > 0) return;
        // The target can outrun the fixed mark, or break line of sight with a column.
        for (Player player : server.getEntitiesOfClass(Player.class, new AABB(mark, mark).inflate(radius,2,radius))) {
            if (!canAttack(player) || !hasLineOfSight(player) || player.position().subtract(mark).horizontalDistanceSqr() > radius * radius) continue;
            if (player.hurt(damageSources().indirectMagic(this, this), kind.damage)) {
                MobEffectInstance effect = kind == SLAG_SHAMAN
                        ? new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 82)
                        : new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45);
                player.addEffect(effect, this);
            }
        }
        server.sendParticles(dust, mark.x, mark.y + .7, mark.z, 42, .9, .9, .9, .05);
        playSound(kind == SLAG_SHAMAN ? SoundEvents.BASALT_BREAK : SoundEvents.AMETHYST_BLOCK_BREAK, 1, .66f);
        mark = null;
    }

    @Override public void performRangedAttack(LivingEntity target, float power) {
        if (!(level() instanceof ServerLevel world) || !hasLineOfSight(target)) return;
        swing(InteractionHand.MAIN_HAND);
        switch (kind) {
            case SLAG_SHAMAN, PRISM_ORACLE -> {
                mark = target.position();
                castTicks = kind == SLAG_SHAMAN ? 24 : 16;
                playSound(SoundEvents.EVOKER_PREPARE_ATTACK, .65f, 1.5f);
            }
            case VERMILION_ARCHER -> {
                for (int i = -1; i <= 1; ++i) {
                    Arrow arrow = new Arrow(level(),this,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW),null);
                    arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
                    arrow.setBaseDamage(1.7);
                    arrow.addEffect(new MobEffectInstance(MobEffects.GLOWING, 85));
                    Vec3 aim = target.getBoundingBox().getCenter().subtract(arrow.position()).yRot(i * .16f);
                    arrow.shoot(aim.x, aim.y + .008 * aim.horizontalDistanceSqr(), aim.z, 1.83f, 1.2f);
                    level().addFreshEntity(arrow);
                }
                playSound(SoundEvents.ARROW_SHOOT, .87f, 1.3f);
            }
            case LUNAR_MOTH, AURORA_JELLY -> {
                if (distanceToSqr(target) > kind.range * kind.range) return;
                boolean moth = kind == LUNAR_MOTH;
                Vec3 start = getEyePosition(), ray = target.getEyePosition().subtract(start);
                for (int i = 0; i < 14; ++i) {
                    Vec3 p = start.add(ray.scale(i / 14.0));
                    world.sendParticles(moth ? ParticleTypes.WAX_ON : ParticleTypes.ELECTRIC_SPARK,
                            p.x, p.y, p.z, 2, .075, .075, .075, .015);
                }
                if (target.hurt(damageSources().indirectMagic(this,this), kind.damage)) {
                    if (moth) target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 35), this);
                    else {
                        heal(2);
                        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 34), this);
                    }
                }
                playSound(moth ? SoundEvents.ALLAY_THROW : SoundEvents.TRIDENT_RETURN, .67f, 1.56f);
            }
            default -> {}
        }
    }

    @Override protected SoundEvent getHurtSound(DamageSource source) {
        return kind.flies ? SoundEvents.AMETHYST_BLOCK_HIT : SoundEvents.DEEPSLATE_HIT;
    }

    @Override protected SoundEvent getDeathSound() {
        return kind.flies ? SoundEvents.AMETHYST_CLUSTER_BREAK : SoundEvents.DEEPSLATE_BREAK;
    }
}
