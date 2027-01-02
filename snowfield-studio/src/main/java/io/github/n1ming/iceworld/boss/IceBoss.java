package io.github.n1ming.iceworld.boss;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

import java.util.List;

public abstract class IceBoss extends Monster {
    public static final int IDLE = 0, STRIKE = 1, SLAM = 2, AIM = 3, CAST = 4, ASCEND = 5;
    private static final EntityDataAccessor<Integer> ACTION =
            SynchedEntityData.defineId(IceBoss.class, EntityDataSerializers.INT);
    // Positive counts down the entrance, negative counts up the farewell.
    private static final EntityDataAccessor<Integer> SCENE =
            SynchedEntityData.defineId(IceBoss.class, EntityDataSerializers.INT);
    private boolean introduced;
    private final Retaliation retaliation=new Retaliation(this);
    private final CourtPatrol patrol=new CourtPatrol(this);

    private final GiantPart[] parts;
    private BlockPos hall;

    protected IceBoss(EntityType<? extends Monster> type, Level level, int xp, boolean giant) {
        super(type, level);
        this.xpReward = xp;
        targetSelector.addGoal(0,retaliation);
        setPersistenceRequired();
        parts = giant ? new GiantPart[]{new GiantPart(this)} : new GiantPart[0];
        if (giant) setId(ENTITY_COUNTER.getAndAdd(1 + parts.length) + 1);
    }

    public static AttributeSupplier.Builder attributes(double hp, double speed, double armor, double stability) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, hp)
                .add(Attributes.ARMOR, armor)
                .add(Attributes.FOLLOW_RANGE, 60)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.KNOCKBACK_RESISTANCE, stability);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACTION, IDLE);
        builder.define(SCENE, 0);
    }

    public final int action() {
        return entityData.get(ACTION);
    }

    public void bindToHall(BlockPos pos) {
        hall=pos.immutable();
        // Goal selectors use this wider boundary, movement is clamped separately.
        restrictTo(hall, 62);
    }

    public int arrivalDuration() { return this instanceof FrostTroll ? 86 : this instanceof SnowGoddess ? 180 : 66; }
    public int departureDuration() { return this instanceof FrostTroll ? 76 : this instanceof SnowGoddess ? 440 : 66; }
    public final int arrivalTicks() { return arrivalDuration()-Math.max(0,entityData.get(SCENE)); }
    public final int departureTicks() { return Math.max(0,-entityData.get(SCENE)); }
    public final boolean inArrival() { return entityData.get(SCENE)>0 && isAlive(); }
    public final void beginArrival() {
        if (level().isClientSide || introduced || !isAlive()) return;
        introduced=true;
        entityData.set(SCENE,arrivalDuration());
        getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
        pose(IDLE);
    }

    @Override public void onAddedToLevel() {
        super.onAddedToLevel();
        patrol.anchor(position());
        beginArrival();
    }

    @Override public boolean isEffectiveAi() { return super.isEffectiveAi() && !inArrival(); }

    @Override public void aiStep() {
        if (inArrival()) {
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        super.aiStep();
    }

    private final CourtAvatars avatar = new CourtAvatars();

    protected final void patrol(double vertical) {
        if(!inArrival() && isAlive() && !isNoAi())patrol.step(vertical);
    }

    protected final Vec3 hallCenter() {
        return hall == null ? null : Vec3.atBottomCenterOf(hall).add(0,.08,0);
    }

    private void confine() {
        Vec3 center=hallCenter();
        if (center==null || !isAlive()) return;
        double radius=ownCeremony()?12:this instanceof FrostTroll ? 25 : 38;
        double dy=getY()-center.y;
        if (this instanceof SnowGoddess goddess) {
            radius=36;
            dy=Mth.clamp(dy,0,4.8);
        }
        Vec3 d=position().subtract(center).multiply(1,0,1);
        if (d.lengthSqr()>radius*radius) d=d.normalize().scale(radius);
        Vec3 goal=(dy < -3 || dy>14) ? center : center.add(d).add(0,dy,0);
        if (distanceToSqr(goal)>1.0e-7) {
            setPos(goal.x,goal.y,goal.z);
            setDeltaMovement(Vec3.ZERO);
        }
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Introduced",introduced);
        tag.putInt("Scene",entityData.get(SCENE));
        if (hall!=null) tag.putLong("PalaceCenter",hall.asLong());
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        introduced=tag.contains("Introduced") ? tag.getBoolean("Introduced") : tag.hasUUID("UUID");
        entityData.set(SCENE,Mth.clamp(tag.getInt("Scene"),-departureDuration(),arrivalDuration()));
        if (tag.contains("PalaceCenter")) bindToHall(BlockPos.of(tag.getLong("PalaceCenter")));
    }

    protected final void pose(int action) {
        entityData.set(ACTION, action);
    }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 1, true, false, null) {
            @Override
            protected AABB getTargetSearchArea(double range) {
                // Snow ridges and the goddess's hover can put players outside
                // vanilla's four-block vertical search even at close range.
                return getBoundingBox().inflate(range, 16, range);
            }
        });
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (parts != null) {
            for (int i = 0; i < parts.length; i++) parts[i].setId(id + i + 1);
        }
    }

    @Override
    public boolean isMultipartEntity() {
        return parts != null && parts.length != 0;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return parts;
    }

    // Clients draw one custom crest for each nearby tracked IceBoss. No second vanilla bar.
    @Override
    public void tick() {
        super.tick();
        if(!isRemoved())avatar.step(this);
        if (!level().isClientSide) {
            if (inArrival()) {
                ceremony(true,arrivalTicks()+1);
                entityData.set(SCENE,entityData.get(SCENE)-1);
            }
            confine();
        }
        for (GiantPart part : parts) part.follow();
    }

    @Override protected void tickDeath() {
        if (level().isClientSide) {
            deathTime=Math.max(1,departureTicks());
            return;
        }
        setDeltaMovement(Vec3.ZERO);
        deathTime=Math.max(deathTime,departureTicks())+1;
        entityData.set(SCENE,-deathTime);
        ceremony(false,deathTime);
        if (deathTime>=departureDuration() && !isRemoved()) {
            level().broadcastEntityEvent(this,(byte)60);
            remove(RemovalReason.KILLED);
        }
    }

    protected boolean ownCeremony() {return false;}

    private void ceremony(boolean arriving,int tick) {
        if(ownCeremony())return;
        int duration=arriving ? arrivalDuration() : departureDuration();
        if (this instanceof FrostTroll) {
            if (tick==1) playSound(arriving ? SoundEvents.WARDEN_EMERGE : SoundEvents.RAVAGER_DEATH,5,.65f);
            if (tick==(arriving?55:43)) {
                playSound(SoundEvents.WARDEN_ATTACK_IMPACT,5,.57f);
                flurry(position(),5,1,26);
            }
            if (tick==duration-13) playSound(arriving ? SoundEvents.RAVAGER_ROAR : SoundEvents.GLASS_BREAK,4,.7f);
        } else if (this instanceof IceEmperor) {
            if (tick==1) playSound(arriving ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE,3,1.5f);
            if (tick==18 || tick==34 || tick==49) {
                playSound(arriving ? SoundEvents.TRIDENT_RETURN : SoundEvents.ANVIL_LAND,1.6f,1.55f-tick*.012f);
            }
            if(tick==duration-8) playSound(SoundEvents.PLAYER_ATTACK_SWEEP,3,.65f);
        } else if(this instanceof SnowGoddess) {
            if (tick==(arriving?128:300))playSound(SoundEvents.TRIDENT_THUNDER.value(),3,.75f);
            if(tick%27==6 && (arriving || tick<264)) {
                playSound(SoundEvents.AMETHYST_BLOCK_CHIME,3,arriving ? .64f+tick*.005f : 1.8f-tick*.004f);
            }
        }
        if (!arriving && tick==duration-5) playSound(SoundEvents.AMETHYST_BLOCK_BREAK,4,.6f);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        // Keep the outer edges of a sweeping arm or spreading wing visible at close range.
        // Damage and movement still use the smaller body hitbox.
        double margin = this instanceof SnowGoddess queen ? queen.currentCast()!=null?78:4
                : this instanceof FrostTroll ? 13 : 2;
        if(this instanceof SnowGoddess q && (q.transforming() || inArrival() || isDeadOrDying()))
            return getBoundingBox().inflate(68,64,68);
        return inArrival() || isDeadOrDying() ? getBoundingBox().inflate(Math.max(margin,22),21,Math.max(margin,22))
                : getBoundingBox().inflate(margin,1,margin);
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != Bosses.FROSTBITE && effect.getEffect() != Bosses.ROOTED
                && super.canBeAffected(effect);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return (inArrival() && !source.is(DamageTypes.GENERIC_KILL))
                || source.is(DamageTypeTags.IS_FREEZING) || source.is(DamageTypes.FALL)
                || (isMultipartEntity() && source.is(DamageTypes.IN_WALL))
                || super.isInvulnerableTo(source);
    }

    protected final void face(LivingEntity target) {
        getLookControl().setLookAt(target, 45, 40);
        float yaw = (float) Math.toDegrees(Math.atan2(target.getZ() - getZ(), target.getX() - getX())) - 90;
        setYRot(Mth.approachDegrees(getYRot(), yaw, 26));
        setYBodyRot(getYRot());
    }

    protected final ServerLevel serverLevel() {
        return (ServerLevel) level();
    }

    protected static boolean vulnerable(Player player) {
        return player.isAlive() && !player.isCreative() && !player.isSpectator();
    }

    @Override public boolean hurt(DamageSource source,float amount) {
        boolean accepted=super.hurt(source,amount);
        if(accepted && amount>0)noticeAttack(source);
        return accepted;
    }

    protected final void noticeAttack(DamageSource source) {
        retaliation.remember(source);
    }

    public final boolean combatant(LivingEntity foe) {
        return retaliation.combatant(foe);
    }

    protected final List<LivingEntity> nearby(Vec3 center, double radius, double vertical) {
        return retaliation.nearby(center,radius,vertical);
    }

    protected final boolean hit(LivingEntity player, float damage, int chillTicks, double push, double lift) {
        if (!player.hurt(damageSources().mobAttack(this), damage)) return false;
        if (chillTicks > 0) player.addEffect(new MobEffectInstance(Bosses.FROSTBITE, chillTicks), this);
        if (push != 0 || lift != 0) {
            Vec3 dir = player.position().subtract(position()).multiply(1, 0, 1).normalize();
            player.push(dir.x * push, lift, dir.z * push);
            player.hurtMarked = true;
        }
        return true;
    }

    protected final void ring(Vec3 center, double radius, int points, ParticleOptions particle) {
        for (int i = 0; i < points; i++) {
            double angle = i * Math.PI * 2 / points;
            serverLevel().sendParticles(particle, center.x + Math.cos(angle) * radius,
                    center.y + 0.25, center.z + Math.sin(angle) * radius, 1, 0.06, 0.1, 0.06, 0.01);
        }
    }

    protected final void flurry(Vec3 center, double width, double height, int count) {
        serverLevel().sendParticles(ParticleTypes.SNOWFLAKE, center.x, center.y + height, center.z,
                count, width, height, width, 0.08);
    }
}
