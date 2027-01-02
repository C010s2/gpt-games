package io.github.n1ming.iceworld.boss;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class FrostOrb extends ThrowableItemProjectile {
    public static final int LIFETIME = 80;

    public FrostOrb(EntityType<? extends FrostOrb> type, Level level) {
        super(type, level);
    }

    static void fire(IceBoss owner, LivingEntity target, boolean boulder) {
        FrostOrb orb = new FrostOrb(Bosses.ORB.get(), owner.level());
        orb.setOwner(owner);
        orb.setPos(owner.getX(), owner.getY() + owner.getBbHeight() * (boulder ? 0.58 : 0.75), owner.getZ());
        orb.setNoGravity(true);
        if (boulder) orb.setItem(new ItemStack(Items.BLUE_ICE));
        Vec3 aim = target.position().add(0, 0.55, 0).subtract(orb.position());
        orb.shoot(aim.x, aim.y, aim.z, boulder ? 1.65f : 1.24f, 0.25f);
        owner.level().addFreshEntity(orb);
        owner.playSound(SoundEvents.SNOWBALL_THROW, 1.4f, boulder ? 0.55f : 1.25f);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.SNOWBALL;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if(target instanceof GiantPart)return false;
        if(target instanceof LivingEntity living && getOwner() instanceof IceBoss boss && !boss.combatant(living))return false;
        return super.canHitEntity(target);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount > LIFETIME) {
            discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel level) || isRemoved()) return;
        Vec3 at = result.getLocation();
        boolean boulder = getItem().is(Items.BLUE_ICE);
        double half = boulder ? 3.25 : 4.5;
        // Real contacts only. A canceled hit, a timeout or phase cleanup must never detonate.
        if (getOwner() instanceof FrostTroll troll && troll.isAlive()) {
            troll.arts().begin(BattleTrace.Kind.IMPACT, at, getDeltaMovement());
        } else if (getOwner() instanceof SnowGoddess queen && queen.isAlive()) {
            queen.arts().begin(BattleTrace.Kind.IMPACT, at, getDeltaMovement());
        }
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.HOSTILE, 1.4f, boulder ? 0.65f : 1.2f);
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 2, 1.1, 0.5, 1.1, 0);
        level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 20, half * 0.56, 0.7, half * 0.56, 0.15);

        // Explicit 9 x 9 footprint. A vanilla explosion would be radial, would
        // scale its reach by twice the power and could damage the arena.
        var blast = damageSources().explosion(this, getOwner());
        // Use the diagonal to get candidates, then test the original square footprint below.
        var victims=getOwner() instanceof IceBoss boss ? boss.nearby(at,half*Math.sqrt(2),half)
                : new java.util.ArrayList<LivingEntity>(level.getPlayers(IceBoss::vulnerable));
        for (var player : victims) {
            Vec3 d = player.position().subtract(at);
            if (Math.abs(d.x) > half || Math.abs(d.z) > half || Math.abs(d.y) > half) continue;
            if (!player.hurt(blast, boulder ? 10f : 6f)) continue;
            player.addEffect(new MobEffectInstance(Bosses.FROSTBITE, 40), getOwner());
            player.addEffect(new MobEffectInstance(boulder ? MobEffects.DIG_SLOWDOWN : MobEffects.WEAKNESS, 55), getOwner());
            Vec3 push = d.multiply(1, 0, 1).normalize().scale(boulder ? 0.75 : 0.28);
            player.push(push.x, boulder ? 0.4 : 0.18, push.z);
            player.hurtMarked = true;
        }
        discard();
    }
}
