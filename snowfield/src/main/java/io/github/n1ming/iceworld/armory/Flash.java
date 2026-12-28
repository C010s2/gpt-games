package io.github.n1ming.iceworld.armory;

import io.github.n1ming.iceworld.Gear;
import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

record Flash(Kind kind, Vec3 at, Vec3 end, boolean melee) {
    enum Kind {
        GLACIER(0x38eaff), QUAKE(0xff9944), FANG(0x7acfff), DAWN(0xffb933),
        SUN(0xffd663), AURORA(0x48ffd9), CLOUD(0xafaaff),
        RAPIER(0xff6531), MAGMA(0xff381c), DISC(0xffd211), PHOENIX(0xff4971), LANCE(0xff8833),
        MOON(0xcf81ff), TIDE(0x397fff), ECLIPSE(0x945cff), CHIME(0x78ffff), ARC(0xc8aaff);
        final int rgb;
        Kind(int rgb){this.rgb=rgb;}
    }

    private static SimpleChannel channel;

    static void register() {
        channel=NetworkRegistry.newSimpleChannel(IceWorld.id("armory_fx"),()->"1","1"::equals,"1"::equals);
        channel.messageBuilder(Flash.class,0,NetworkDirection.PLAY_TO_CLIENT)
            .encoder(Flash::write).decoder(Flash::read)
            .consumerMainThread((flash,ctx)->WeaponVfx.add(flash)).add();
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, Flash::attack);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, Flash::blade);
        MinecraftForge.EVENT_BUS.addListener(Flash::hint);
    }

    private static void hint(ItemTooltipEvent e) {
        if (Gear.SWORD.isPresent() && e.getItemStack().is(Gear.SWORD.get()))
            e.getToolTip().add(Component.translatable("skill.ice_world.glacier").withStyle(net.minecraft.ChatFormatting.AQUA));
    }

    private static void blade(PlayerInteractEvent.RightClickItem e) {
        Player p=e.getEntity();
        if (!e.getItemStack().is(Gear.SWORD.get()) || p.getCooldowns().isOnCooldown(Gear.SWORD.get())) return;
        if (p.level() instanceof ServerLevel world) Relic.cleave(world,p,e.getHand(),true);
        e.setCancellationResult(InteractionResult.sidedSuccess(p.level().isClientSide));
        e.setCanceled(true);
    }

    private static void attack(AttackEntityEvent e) {
        var p=e.getEntity();
        if (!(p.level() instanceof ServerLevel world) || !(e.getTarget() instanceof LivingEntity target)
                || p.getAttackStrengthScale(.5f)<.33f) return;
        var item=p.getMainHandItem().getItem();
        Kind kind=null;
        if(item==Gear.SWORD.get()) kind=Kind.GLACIER;
        else if(item instanceof Arms.Maul) kind=Kind.QUAKE;
        else if(item instanceof Arms.Cleaver) kind=Kind.FANG;
        else if(item instanceof Arms.Saber) kind=Kind.DAWN;
        else if(item instanceof Arms.Staff staff) kind=staff.set==Armory.ForgeSet.BOREAL?Kind.CLOUD:Kind.SUN;
        else if(item instanceof Arms.Glaive) kind=Kind.AURORA;
        else if(item instanceof Relic relic) kind=relic.spec.kind;
        if(kind!=null) {
            Vec3 start=p.getEyePosition();
            Vec3 hit=target.getBoundingBox().clip(start,start.add(p.getLookAngle().scale(8)))
                .orElse(target.getBoundingBox().getCenter());
            new Flash(kind,start,hit,true).send(world);
        }
    }

    static void cast(Player p, Kind kind) {
        cast(p,kind,p.position(),p.position().add(Vec3.directionFromRotation(0,p.getYRot())));
    }
    static void cast(Player p,Kind kind,Vec3 at,Vec3 end) {
        if (p.level() instanceof ServerLevel level) new Flash(kind,at,end,false).send(level);
    }
    private void send(ServerLevel level) {
        channel.send(PacketDistributor.NEAR.with(PacketDistributor.TargetPoint.p(at.x,at.y,at.z,80,level.dimension())),this);
    }
    private void write(FriendlyByteBuf buf) {
        buf.writeEnum(kind).writeBoolean(melee);
        for (Vec3 v:new Vec3[]{at,end}) buf.writeDouble(v.x).writeDouble(v.y).writeDouble(v.z);
    }
    private static Vec3 point(FriendlyByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
    private static Flash read(FriendlyByteBuf b) {
        Kind kind=b.readEnum(Kind.class);
        boolean melee=b.readBoolean();
        return new Flash(kind,point(b),point(b),melee);
    }
}
