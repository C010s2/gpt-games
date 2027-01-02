package io.github.n1ming.iceworld.boss;

import io.github.n1ming.iceworld.Gear;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class IceEmperor extends IceBoss {
    public static final double REACH = 3.65;
    private int swordTicks;
    private int arrowTicks;
    private int combo;

    private static final EntityDataAccessor<CompoundTag> ARTS =
        SynchedEntityData.defineId(IceEmperor.class,EntityDataSerializers.COMPOUND_TAG);
    private final BattleTrace arts=new BattleTrace(this,ARTS);
    public BattleTrace arts(){return arts;}
    @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder){
        super.defineSynchedData(builder);
        builder.define(ARTS,new CompoundTag());
    }
    public IceEmperor(EntityType<? extends IceEmperor> type, Level level) {
        super(type, level, 190, false);
        getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT).setBaseValue(1.1f);
        if (!level.isClientSide) equip(true);
        setDropChance(EquipmentSlot.MAINHAND, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(0, new FloatGoal(this));
    }

    private void equip(boolean melee) {
        var item = melee ? Gear.SWORD.get() : Gear.BOW.get();
        if (!getMainHandItem().is(item)) setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (swordTicks > 0) swordTicks--;
        if (arrowTicks > 0) arrowTicks--;
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            equip(true);
            pose(IDLE);
            patrol(getDeltaMovement().y);
            return;
        }

        face(target);
        boolean melee = distanceToSqr(target) <= REACH * REACH;
        if (melee) arrowTicks = 0;
        equip(melee);
        if (!hasLineOfSight(target)) {
            pose(IDLE);
            if (tickCount % 8 == 0) getNavigation().moveTo(target, 1.18);
            return;
        }

        getNavigation().stop();
        if (melee) {
            if (swordTicks > 0) {
                if (swordTicks <= 4) pose(IDLE);
                return;
            }
            slash(target);
        } else {
            // The first arrow leaves on the weapon-switch tick. The interval is
            // between arrows, independent of sword recovery and item use duration.
            pose(AIM);
            if (arrowTicks <= 0) {
                fire(target);
                arrowTicks = 11;
            }
            if (distanceToSqr(target) > 10 * 10 && onGround()) {
                Vec3 dir = target.position().subtract(position()).multiply(1, 0, 1).normalize();
                setDeltaMovement(dir.x * 0.13, getDeltaMovement().y, dir.z * 0.13);
                if (horizontalCollision) getJumpControl().jump();
            }
        }
    }

    @Override public void tick(){
        super.tick();
        arts.step();
    }
    public boolean invokeStrike(int index,LivingEntity target){
        if(level().isClientSide || !isAlive() || inArrival() || target==null || target.level()!=level()
                || index<0 || index>1)return false;
        face(target);
        equip(index==0);
        if(index==0)slash(target);
        else {pose(AIM);fire(target);arrowTicks=11;}
        return true;
    }
    private void slash(LivingEntity target) {
        combo = (combo + 1) % 3;
        pose(STRIKE);
        swing(InteractionHand.MAIN_HAND);
        Vec3 to = target.position().subtract(position()).multiply(1, 0, 1).normalize();
        arts.blade(to,target.getUUID());
        // Two lateral cuts followed by a straight lunge.
        Vec3 step = switch (combo) {
            case 1 -> to.yRot(1.18f).scale(0.49);
            case 2 -> to.yRot(-1.18f).scale(0.49);
            default -> to.scale(0.56);
        };
        setDeltaMovement(step.x, getDeltaMovement().y, step.z);
        playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2f, combo == 0 ? 0.9f : 1.5f);
        if (target.hurt(damageSources().mobAttack(this), combo == 0 ? 9f : 7f)) {
            target.addEffect(new MobEffectInstance(Bosses.FROSTBITE, 60), this);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40), this);
        }
        swordTicks = combo == 0 ? 13 : 10;
    }

    private void fire(LivingEntity target) {
        Arrow arrow = new Arrow(level(),this,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW),null);
        io.github.n1ming.iceworld.bow.CrystalBow.markImperial(arrow);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        arrow.setBaseDamage(2.1);
        Vec3 aim = target.position().add(0, target.getBbHeight() * 0.53, 0).subtract(arrow.position());
        double flight = aim.horizontalDistance() / 2.5;
        arrow.shoot(aim.x, aim.y + 0.026 * flight * flight, aim.z, 2.5f, 0.32f);
        if(level().addFreshEntity(arrow))arts.begin(BattleTrace.Kind.GATE,arrow.position(),arrow.getDeltaMovement().normalize());
        playSound(SoundEvents.ARROW_SHOOT, 1.0f, 1.28f);
    }

    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.STRAY_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.STRAY_DEATH; }
}
