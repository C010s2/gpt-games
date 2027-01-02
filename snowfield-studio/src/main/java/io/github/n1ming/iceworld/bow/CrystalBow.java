package io.github.n1ming.iceworld.bow;

import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.world.SnowWorld;
import io.github.n1ming.iceworld.boss.Bosses;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.network.codec.StreamCodec;

import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public final class CrystalBow extends BowItem {
    private static final String MARK = "ice_world:crystal_shot";
    private static final String IMPERIAL = "ice_world:imperial_shot";
    private static final String BURST = "ice_world:burst_spent";


    @Override public boolean isValidRepairItem(ItemStack stack, ItemStack material) {
        return material.is(SnowWorld.STAR_ICE.get().asItem()) || super.isValidRepairItem(stack, material);
    }

    public CrystalBow() {
        super(new Properties().durability(1076).fireResistant().rarity(Rarity.EPIC));
    }

    public static void register(IEventBus bus) {
        bus.addListener((RegisterPayloadHandlersEvent event)->event.registrar("2").playToClient(Flash.TYPE,
            StreamCodec.ofMember(Flash::write,Flash::read),(p,ctx)->CrystalVfx.receive(p)));



        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, CrystalBow::launch);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, CrystalBow::impact);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, CrystalBow::damage);
    }

    // Do not replace the ammunition entity. The vanilla bow pipeline still owns draw
    // strength, durability, pickups, tipped/spectral arrows and all enchantments.
    @Override public AbstractArrow customArrow(AbstractArrow arrow,ItemStack projectile,ItemStack weapon) {
        mark(arrow);
        return arrow;
    }

    public static void markImperial(AbstractArrow arrow) {
        mark(arrow);
        arrow.getPersistentData().putBoolean(IMPERIAL,true);
    }

    private static void mark(AbstractArrow arrow) {
        arrow.getPersistentData().putBoolean(MARK,true);
        arrow.setSoundEvent(SoundEvents.AMETHYST_CLUSTER_BREAK);
    }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(getDescriptionId()+".info").withStyle(ChatFormatting.AQUA));
    }

    // Two server-to-client messages per shot. Trail interpolation, rings and
    // facets are drawn locally, with no per-frame packets or lingering entities.
    record Flash(int id, Vec3 at, Vec3 velocity, boolean hit, boolean full) implements CustomPacketPayload {
        private static final Type<Flash> TYPE=new Type<>(IceWorld.id("crystal_vfx"));
        public Type<Flash> type(){return TYPE;}
        void write(FriendlyByteBuf b) {
            b.writeVarInt(id).writeDouble(at.x).writeDouble(at.y).writeDouble(at.z)
                    .writeFloat((float)velocity.x).writeFloat((float)velocity.y).writeFloat((float)velocity.z)
                    .writeBoolean(hit).writeBoolean(full);
        }
        static Flash read(FriendlyByteBuf b) {
            return new Flash(b.readVarInt(),new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),
                    new Vec3(b.readFloat(),b.readFloat(),b.readFloat()),b.readBoolean(),b.readBoolean());
        }
        void send(ServerLevel level) {
        PacketDistributor.sendToPlayersNear(level,null,at.x,at.y,at.z,100,this);
        }
    }

    private static void launch(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || !(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof AbstractArrow arrow) || !arrow.getPersistentData().getBoolean(MARK)) return;
        if (!arrow.getPersistentData().getBoolean(IMPERIAL))
            new Flash(arrow.getId(),arrow.position(),arrow.getDeltaMovement(),false,arrow.isCritArrow()).send(level);
        level.playSound(null,arrow.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,
                arrow.getOwner() instanceof Player ? SoundSource.PLAYERS : SoundSource.HOSTILE,.85f,arrow.isCritArrow()?1.5f:1.1f);
    }

    private static void damage(LivingDamageEvent.Post event) {
        if (event.getNewDamage()<=0 || !(event.getSource().getDirectEntity() instanceof AbstractArrow arrow)
                || !arrow.getPersistentData().getBoolean(MARK)) return;
        // A tipped arrow paints a vanilla potion trail. Imperial magic applies on damage instead.
        if (arrow.getPersistentData().getBoolean(IMPERIAL)) {
            LivingEntity target=event.getEntity();
            target.addEffect(new MobEffectInstance(Bosses.ROOTED,7),arrow.getOwner());
            target.addEffect(new MobEffectInstance(Bosses.FROSTBITE,40),arrow.getOwner());
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,45),arrow.getOwner());
        } else if (arrow.getOwner() instanceof Player player) freeze(event.getEntity(),player,10);
    }

    private static void freeze(LivingEntity target,Player player,int ticks) {
        target.addEffect(new MobEffectInstance(Bosses.ROOTED,ticks),player);
        target.addEffect(new MobEffectInstance(Bosses.FROSTBITE,40),player);
    }

    private static void impact(ProjectileImpactEvent e) {
        if (!(e.getProjectile() instanceof AbstractArrow arrow) || !(arrow.level() instanceof ServerLevel level)
                || !arrow.getPersistentData().getBoolean(MARK) || arrow.getPersistentData().getBoolean(BURST)
                || e.getRayTraceResult().getType()==HitResult.Type.MISS) return;
        if(arrow.getOwner() instanceof io.github.n1ming.iceworld.boss.IceEmperor emperor
                && e.getRayTraceResult() instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity mob && !emperor.combatant(mob)){
            e.setCanceled(true);
            return;
        }
        arrow.getPersistentData().putBoolean(BURST,true);
        Vec3 at=e.getRayTraceResult().getLocation();
        boolean full=arrow.isCritArrow() && arrow.getOwner() instanceof Player;
        boolean imperial=arrow.getPersistentData().getBoolean(IMPERIAL);
        if (!imperial)new Flash(arrow.getId(),at,arrow.getDeltaMovement(),true,full).send(level);
        level.playSound(null,BlockPos.containing(at),SoundEvents.GLASS_BREAK,
                imperial?SoundSource.HOSTILE:SoundSource.PLAYERS,full?.83f:.44f,1.6f);
        if (!full || !(arrow.getOwner() instanceof Player owner)) return;
        level.playSound(null,BlockPos.containing(at),SoundEvents.TRIDENT_RETURN,SoundSource.PLAYERS,.8f,1.5f);
        Vec3 source=at.subtract(arrow.getDeltaMovement().normalize().scale(.06));
        // Direct impact stays in the unmodified arrow damage pipeline. The radial
        // shards only target nearby hostile creatures, never players or pets.
        for (LivingEntity mob:level.getEntitiesOfClass(LivingEntity.class,new AABB(at,at).inflate(3.5),
                victim->victim instanceof Enemy && victim.isAlive() && !owner.isAlliedTo(victim)
                        && victim.getBoundingBox().distanceToSqr(at)<=12.25)) {
            if (e.getRayTraceResult() instanceof EntityHitResult hit
                    && (hit.getEntity().is(mob) || mob.is(hit.getEntity()))) continue;
            var ray=new ClipContext(source,mob.getBoundingBox().getCenter(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner);
            if (level.clip(ray).getType()!=HitResult.Type.MISS) continue;
            if (mob.hurt(level.damageSources().arrow(arrow,owner),4f)) freeze(mob,owner,14);
        }
    }
}
