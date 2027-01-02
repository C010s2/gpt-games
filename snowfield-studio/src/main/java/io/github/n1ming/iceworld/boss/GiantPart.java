package io.github.n1ming.iceworld.boss;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * Vanilla's chunk-section query searches only four blocks below a projectile.
 * A Forge part also participates in hits far above the boss's feet and across
 * chunk borders. The parent still owns all damage rules and synchronized data.
 */
final class GiantPart extends PartEntity<IceBoss> {
    GiantPart(IceBoss parent) {
        super(parent);
    }

    void follow() {
        setPos(getParent().position());
        setBoundingBox(getParent().getBoundingBox());
    }

    @Override
    public boolean isPickable() {
        return getParent().isAlive() && getParent().getBbHeight() > 4;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return isPickable() && getParent().hurt(source, amount);
    }

    @Override
    public boolean is(Entity other) {
        return other == this || other == getParent();
    }

    @Override
    public ItemStack getPickResult() {
        return getParent().getPickResult();
    }

    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
