package io.github.n1ming.iceworld.boss;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

final class Rooted extends MobEffect {
    private static final String KEY = "ice_world:anchor";

    Rooted() {
        super(MobEffectCategory.HARMFUL, 0x92cfff);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, "89dad3dd-20cc-45b2-95ea-2680a13a1511",
                -1.0, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    private static void anchor(LivingEntity target) {
        CompoundTag pos = new CompoundTag();
        pos.putDouble("X", target.getX());
        pos.putDouble("Y", target.getY());
        pos.putDouble("Z", target.getZ());
        pos.putString("Level", target.level().dimension().location().toString());
        target.getPersistentData().put(KEY, pos);
    }

    @Override
    public void addAttributeModifiers(LivingEntity target, AttributeMap attributes, int amplifier) {
        super.addAttributeModifiers(target, attributes, amplifier);
        anchor(target);
    }

    @Override
    public void removeAttributeModifiers(LivingEntity target, AttributeMap attributes, int amplifier) {
        super.removeAttributeModifiers(target, attributes, amplifier);
        target.getPersistentData().remove(KEY);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity target, int amplifier) {
        if (target.isPassenger() || target.isSpectator()) return;
        target.setDeltaMovement(Vec3.ZERO);
        target.setJumping(false);
        if (!(target.level() instanceof ServerLevel level)) return;
        if (target.tickCount % 2 == 0) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY() + 0.35,
                    target.getZ(), 5, 0.36, 0.18, 0.36, 0.02);
        }
        CompoundTag data = target.getPersistentData().getCompound(KEY);
        Vec3 pos = new Vec3(data.getDouble("X"), data.getDouble("Y"), data.getDouble("Z"));
        Vec3 offset = pos.subtract(target.position());
        // Never undo dimension changes, long teleports, or place the victim inside blocks.
        if (!level.dimension().location().toString().equals(data.getString("Level"))
                || offset.lengthSqr() > 9 || !level.noCollision(target, target.getBoundingBox().move(offset))) {
            anchor(target);
        } else if (offset.lengthSqr() > 0.0025) {
            target.teleportTo(pos.x, pos.y, pos.z);
        }
    }
}
