package io.github.n1ming.iceworld;

import io.github.n1ming.iceworld.boss.Bosses;
import io.github.n1ming.iceworld.bow.CrystalBow;
import io.github.n1ming.iceworld.world.Ritual;
import io.github.n1ming.iceworld.world.SnowWorld;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import io.github.n1ming.iceworld.world.Palace;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;
import java.util.List;

public final class Gear {
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ITEM, IceWorld.ID);
    public static final Supplier<Item> COMPASS = ITEMS.register("snow_compass", Passage::new);
    public static final Supplier<Item> TUSK = ITEMS.register("troll_tusk", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final Supplier<Item> SIGNET = ITEMS.register("imperial_signet", () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final Supplier<Item> SWORD = ITEMS.register("millennial_ice_sword", IceBlade::new);
    public static final Supplier<Item> BOW = ITEMS.register("crystal_bow", CrystalBow::new);
    public static final Supplier<Item> HEART = ITEMS.register("heart_of_winter", Heart::new);

    static void register(IEventBus bus) {
        for (var court : Ritual.Court.values()) {
            ITEMS.register(court.key, () -> new Challenge(court));
            // Legacy 1.1 stacks can still guide the player, but have no spawn-egg behaviour.
            ITEMS.register(court.legacy, () -> new Challenge(court));
        }
        ITEMS.register(bus);
    }

    static void hint(Item item, List<Component> lines) {
        lines.add(Component.translatable(item.getDescriptionId() + ".info").withStyle(ChatFormatting.AQUA));
    }

    static InteractionResultHolder<ItemStack> error(Player player, ItemStack stack, String message) {
        player.displayClientMessage(Component.translatable("msg.ice_world." + message).withStyle(ChatFormatting.GOLD), true);
        return InteractionResultHolder.fail(stack);
    }

    private static final class Challenge extends Item {
        private final Ritual.Court court;
        private boolean nearMirror(ServerLevel world,Player player) {
            var origin=Palace.at(world,player.blockPosition(),court.structure);
            return origin!=null && Ritual.node(origin,2).closerToCenterThan(player.position(),4);
        }
        Challenge(Ritual.Court court) {
            super(new Properties().rarity(Rarity.RARE).stacksTo(16));
            this.court = court;
        }

        @Override public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity user) {return court==Ritual.Court.STAR?72000:0;}
        @Override public UseAnim getUseAnimation(ItemStack stack) {return UseAnim.SPYGLASS;}
        @Override public void onUseTick(Level level,LivingEntity entity,ItemStack stack,int remaining) {
            if(court==Ritual.Court.STAR && level instanceof ServerLevel world && entity instanceof Player player)
                Ritual.reflect(world,player,stack,getUseDuration(stack,entity)-remaining);
        }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if(court==Ritual.Court.STAR && level.dimension().equals(SnowWorld.KEY) && player.getXRot()<=-65 && !player.isShiftKeyDown()) {
                if(level.isClientSide || nearMirror((ServerLevel)level,player)) {
                    player.startUsingItem(hand);
                    return InteractionResultHolder.consume(stack);
                }
            }
            if (!(level instanceof ServerLevel world)) return InteractionResultHolder.success(stack);
            if (!world.dimension().equals(SnowWorld.KEY)) return error(player,stack,"wrong_realm");
            if (level.getDifficulty()==Difficulty.PEACEFUL) return error(player,stack,"peaceful");
            BlockPos current = Palace.at(world,player.blockPosition(),court.structure);
            BlockPos seat=court==Ritual.Court.STAR?io.github.n1ming.iceworld.world.WinterThrone.get(world).palace():null;
            BlockPos center = current!=null?current:seat!=null?seat:Palace.locate(world,player.blockPosition(),court.structure);
            player.getCooldowns().addCooldown(this,20);
            if (center==null) return error(player,stack,"missing_palace");
            Component name = Component.translatable("structure.ice_world."+court.structure);
            BlockPos goal = center.offset(0,1,current==null ? 98 : -24);
            if (player.isShiftKeyDown() || current!=null) {
                player.displayClientMessage(Component.translatable(current==null ? "msg.ice_world.route" : "msg.ice_world.deep",
                        name,goal.getX(),goal.getY(),goal.getZ()).withStyle(ChatFormatting.AQUA),true);
                if(current!=null) {
                      Ritual.trail(world,player,goal,court);
                      if(goal.closerToCenterThan(player.position(),18))
                          player.displayClientMessage(Component.translatable("msg.ice_world.ritual_"+court.key).withStyle(ChatFormatting.GOLD),true);
                  }
                return InteractionResultHolder.consume(stack);
            }
            if (!(player instanceof ServerPlayer visitor) || player.isPassenger()) return error(player,stack,"blocked");
            for (int dz=98;dz>=94;--dz) for (int dx : new int[]{0,2,-2,4,-4}) {
                BlockPos gate=center.offset(dx,1,dz);
                if (!Passage.safe(world,gate)) continue;
                world.getChunkSource().addRegionTicket(TicketType.POST_TELEPORT,new ChunkPos(gate),1,visitor.getId());
                visitor.teleportTo(world,gate.getX()+.5,gate.getY()+.08,gate.getZ()+.5,180,0);
                visitor.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
                visitor.fallDistance=0;
                visitor.displayClientMessage(Component.translatable("msg.ice_world.gate",name).withStyle(ChatFormatting.AQUA),true);
                world.playSound(null,gate,SoundEvents.BEACON_ACTIVATE,SoundSource.PLAYERS,1,.75f);
                return InteractionResultHolder.consume(stack);
            }
            return error(player,stack,"unsafe");
        }

        @Override public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext level, List<Component> lines, TooltipFlag flag) {
            hint(this,lines);
            lines.add(Component.translatable("msg.ice_world.ritual_"+court.key).withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable("item.ice_world.challenge").withStyle(ChatFormatting.GRAY));
        }
    }

    private static final class IceBlade extends SwordItem {
        @Override public boolean isValidRepairItem(ItemStack stack, ItemStack material) {
            return material.is(SnowWorld.STAR_ICE.get().asItem()) || super.isValidRepairItem(stack, material);
        }
        IceBlade() { super(Tiers.NETHERITE,new Properties().attributes(createAttributes(Tiers.NETHERITE,5,-2.0f)).fireResistant().rarity(Rarity.EPIC)); }
        @Override public boolean hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity owner) {
            victim.addEffect(new MobEffectInstance(Bosses.FROSTBITE,60),owner);
            return super.hurtEnemy(stack,victim,owner);
        }
        @Override public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext level, List<Component> lines, TooltipFlag flag) { hint(this,lines); }
    }

    private static final class Heart extends Item {
        Heart() { super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)); }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (player instanceof ServerPlayer server) {
                server.removeEffect(Bosses.ROOTED);
                server.removeEffect(Bosses.FROSTBITE);
                server.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                server.setTicksFrozen(0);
                server.addEffect(new MobEffectInstance(MobEffects.REGENERATION,120,1));
                server.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,240,1));
                server.getCooldowns().addCooldown(this,900);
                level.playSound(null,player.blockPosition(),SoundEvents.BEACON_ACTIVATE,SoundSource.PLAYERS,1,1.35f);
            }
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand),level.isClientSide);
        }
        @Override public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext level, List<Component> lines, TooltipFlag flag) {
            hint(this,lines);
            for(int i=1;i<=3;i++)lines.add(Component.translatable(getDescriptionId()+".lore"+i)
                    .withStyle(ChatFormatting.ITALIC,ChatFormatting.GRAY));
        }
    }
}
