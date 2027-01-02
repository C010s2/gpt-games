package io.github.n1ming.iceworld.boss;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

final class Frostbite extends MobEffect {
    private static final ResourceKey<DamageType> COLD = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath("ice_world", "frostbite"));

    Frostbite() {
        super(MobEffectCategory.HARMFUL, 0x6fdfff);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, io.github.n1ming.iceworld.IceWorld.id("frostbite"),
                -0.22, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity target, int amplifier) {
        if (!(target.level() instanceof ServerLevel level) || !target.isAlive()) return true;
        // Keep the frost vignette below the vanilla powdered-snow damage threshold.
        if (target.canFreeze()) {
            target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze() - 4));
        }
        // This damage type has its own cooldown tag, so the triggering arrow or
        // explosion cannot absorb the freezing damage during vanilla hurt frames.
        target.hurt(new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(COLD)), 1.0f + Math.min(2, amplifier) * 0.5f);

        return true;
    }
}
