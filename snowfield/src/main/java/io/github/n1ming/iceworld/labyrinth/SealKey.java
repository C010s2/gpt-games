package io.github.n1ming.iceworld.labyrinth;

import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.boss.IceBoss;
import io.github.n1ming.iceworld.labyrinth.Labyrinth.Order;
import io.github.n1ming.iceworld.world.SnowWorld;
import io.github.n1ming.iceworld.world.BattleDebris;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.List;

final class SealKey extends Item {
    private static final String LINK="ice_world:maze_altar";
    private static final Block BUSY=Blocks.REINFORCED_DEEPSLATE;
    private final Order order;
    SealKey(Order order){super(new Properties().rarity(Rarity.RARE).stacksTo(16));this.order=order;}
    @Override public void appendHoverText(ItemStack stack,Level level,List<Component> lines,TooltipFlag flag){
        lines.add(Component.translatable("structure.ice_world."+order.site).withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable("msg.ice_world.lab_way").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable(getDescriptionId()+".info").withStyle(ChatFormatting.GOLD));
    }
    private static InteractionResult say(Player p,String key,Object...args){
        p.displayClientMessage(Component.translatable("msg.ice_world."+key,args).withStyle(ChatFormatting.AQUA),true);
        return InteractionResult.CONSUME;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand hand){
        ItemStack item=p.getItemInHand(hand);
        if(!(level instanceof ServerLevel world))return InteractionResultHolder.success(item);
        if(!level.dimension().equals(SnowWorld.KEY))say(p,"wrong_realm");
        else if(world.getDifficulty()==Difficulty.PEACEFUL)say(p,"peaceful");
        else{
            BlockPos origin=Labyrinth.center(world,p.blockPosition(),order,false);
            boolean inside=origin!=null;
            if(!inside)origin=Labyrinth.center(world,p.blockPosition(),order,true);
            var title=Component.translatable("structure.ice_world."+order.site);
            if(origin==null)say(p,"missing_palace");
            else if(inside){
                BlockPos goal=origin.offset(0,11,-23);
                if(p.distanceToSqr(Vec3.atCenterOf(goal))<16*16)
                    p.displayClientMessage(Component.translatable(getDescriptionId()+".info").withStyle(ChatFormatting.GOLD),true);
                else say(p,"lab_goal",title,origin.getX()-60,origin.getX()+60,origin.getZ()+50,goal.getX(),goal.getY(),goal.getZ());
            }else{
                var gate=origin.offset(0,1,96);
                if(p.isShiftKeyDown())say(p,"route",title,gate.getX(),gate.getY(),gate.getZ());
                else if(p instanceof ServerPlayer visitor && !p.isPassenger()){
                    for(int dx:new int[]{0,2,-2,4,-4}){
                        var pos=gate.offset(dx,0,0);
                        Vec3 to=Vec3.atBottomCenterOf(pos).add(0,.14,0);
                        if(!world.getBlockState(pos.below()).isFaceSturdy(world,pos.below(),Direction.UP)
                                || !world.noCollision(visitor,visitor.getBoundingBox().move(to.subtract(visitor.position()))))continue;
                        world.getChunkSource().addRegionTicket(TicketType.POST_TELEPORT,new ChunkPos(pos),1,p.getId());
                        visitor.teleportTo(world,to.x,to.y,to.z,180,0);
                        visitor.setDeltaMovement(Vec3.ZERO);visitor.fallDistance=0;
                        visitor.getCooldowns().addCooldown(this,16);
                        world.playSound(null,pos,SoundEvents.BEACON_ACTIVATE,SoundSource.PLAYERS,2,.83f);
                        say(p,"lab_way");return InteractionResultHolder.consume(item);
                    }
                    say(p,"unsafe");
                }else say(p,"blocked");
            }
        }
        return InteractionResultHolder.consume(item);
    }

    static void finish(EntityLeaveLevelEvent event){
        if(!(event.getEntity() instanceof IceBoss boss) || !(event.getLevel() instanceof ServerLevel level)
                || boss.getRemovalReason()==null || !boss.getRemovalReason().shouldDestroy()
                || !boss.getPersistentData().contains(LINK))return;
        var pos=BlockPos.of(boss.getPersistentData().getLong(LINK));
        if(!level.getBlockState(pos).is(BUSY))return;
        for(var o:Order.values())if(boss.getType()==ForgeRegistries.ENTITY_TYPES.getValue(IceWorld.id(o.warden)))
            level.setBlockAndUpdate(pos,o.altar.defaultBlockState());
    }
    private InteractionResult hint(Player player){
        player.displayClientMessage(Component.translatable(getDescriptionId()+".info").withStyle(ChatFormatting.GOLD),true);
        return InteractionResult.CONSUME;
    }
    private static void chime(ServerLevel level,BlockPos pos,float pitch){
        level.playSound(null,pos,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,2.5f,pitch);
        level.sendParticles(ParticleTypes.WAX_ON,pos.getX()+.5,pos.getY()+1.5,pos.getZ()+.5,40,.4,.6,.4,.02);
    }
    @Override public InteractionResult useOn(UseOnContext ctx){
        if(!(ctx.getLevel() instanceof ServerLevel world))return InteractionResult.SUCCESS;
        Player p=ctx.getPlayer();BlockPos pos=ctx.getClickedPos();
        if(p==null || p.isSpectator() || !world.dimension().equals(SnowWorld.KEY))return InteractionResult.FAIL;
        if(world.getDifficulty()==Difficulty.PEACEFUL)return say(p,"peaceful");
        if(!pos.closerToCenterThan(p.position(),6))return say(p,"stand_close");
        BlockPos origin=Labyrinth.center(world,pos,order,false);
        if(origin==null)return say(p,"false_altar");
        BlockPos spawn=origin.offset(0,11,-52),center=origin.offset(0,11,-23);
        BlockPos west=center.west(8),east=center.east(8);
        if(!pos.equals(center) && !(order==Order.BELL && (pos.equals(west)||pos.equals(east))))return hint(p);
        if(world.getBlockState(center).is(BUSY) || !world.getEntitiesOfClass(IceBoss.class,new AABB(spawn).inflate(26,26,26)).isEmpty())
            return say(p,"busy");
        if(!world.getBlockState(center).is(order.altar))return say(p,"false_altar");
        if(order==Order.BELL){
            boolean w=world.getBlockState(west).is(Blocks.GOLD_BLOCK),e=world.getBlockState(east).is(Blocks.GOLD_BLOCK);
            if(!w&&!world.getBlockState(west).is(order.altar)||!e&&!world.getBlockState(east).is(order.altar))return say(p,"false_altar");
            if((pos.equals(west)&&!w&&!e)||(pos.equals(east)&&w&&!e)){
                world.setBlockAndUpdate(pos,Blocks.GOLD_BLOCK.defaultBlockState());
                chime(world,pos,w?1.12f:.75f);return say(p,"lab_note",w?2:1);
            }
            if(!pos.equals(center)||!w||!e){
                for(var q:List.of(west,east))world.setBlockAndUpdate(q,order.altar.defaultBlockState());
                return say(p,"lab_order");
            }
        }
        ItemStack off=p.getOffhandItem();
        if(order==Order.FIRE&&!off.is(Items.FLINT_AND_STEEL) || order==Order.THORN&&!off.is(Items.POPPY))return hint(p);
        if(order==Order.PRISM){
            BlockPos tile=center.south(3).below();
            if(!p.blockPosition().equals(tile.above())||!world.getBlockState(tile).is(Blocks.AMETHYST_BLOCK))return hint(p);
        }
        if(!world.isPositionEntityTicking(spawn))return say(p,"loading");
        var type=ForgeRegistries.ENTITY_TYPES.getValue(IceWorld.id(order.warden));
        if(type==null||!(type.create(world) instanceof IceBoss boss))return say(p,"no_site");
        boss.moveTo(spawn.getX()+.5,spawn.getY()+.08,spawn.getZ()+.5,0,0);
        boss.bindToHall(spawn);
        boss.getPersistentData().putLong(LINK,center.asLong());
        boss.beginArrival();
        if(!clear(world,spawn)||!world.noCollision(boss)||!world.getEntitiesOfClass(Player.class,boss.getBoundingBox(),a->!a.isSpectator()).isEmpty()
                || !world.addFreshEntity(boss))return say(p,"no_site");
        world.setBlockAndUpdate(center,BUSY.defaultBlockState());
        if(order==Order.BELL){
            for(var q:List.of(west,east))world.setBlockAndUpdate(q,order.altar.defaultBlockState());
            chime(world,center,1.51f);
        }
        if(!p.isCreative()){
            ctx.getItemInHand().shrink(1);
            if(order==Order.THORN)off.shrink(1);
            if(order==Order.FIRE)off.hurtAndBreak(1,p,user->user.broadcastBreakEvent(InteractionHand.OFF_HAND));
        }
        var particle=switch(order){case FIRE->ParticleTypes.FLAME;case BELL->ParticleTypes.WAX_ON;
            case THORN->ParticleTypes.CHERRY_LEAVES;case PRISM->ParticleTypes.END_ROD;};
        for(int i=0;i<=48;i++){
            double t=i/48.,a=t*Math.PI*6;
            world.sendParticles(particle,center.getX()+.5+Math.cos(a)*1.7,center.getY()+2+Math.sin(a)*1.4+6*Math.sin(t*Math.PI),
                    center.getZ()+.5-29*t,5,.23,.24,.25,.04);
        }
        return say(p,"awake",boss.getName());
    }
    private boolean clear(ServerLevel level,BlockPos spawn){
        BattleDebris debris=switch(order){
            case FIRE -> BattleDebris.MAGMA;
            case BELL -> BattleDebris.PILLAR;
            case THORN -> BattleDebris.BRIAR;
            case PRISM -> BattleDebris.WEB;
        };
        var pos=new BlockPos.MutableBlockPos();
        for(int dx=-23;dx<=23;dx++)for(int dz=-23;dz<=23;dz++){
            if(dx*dx+dz*dz>529)continue;
            int x=spawn.getX()+dx,z=spawn.getZ()+dz;
            var chunk=level.getChunk(x>>4,z>>4);
            for(int y=spawn.getY();y<spawn.getY()+23;y++){
                pos.set(x,y,z);var state=chunk.getBlockState(pos);
                if(state.isAir() || state.is(Blocks.SNOW) && state.getValue(SnowLayerBlock.LAYERS)==1)continue;
                if(debris.permits(level,spawn,pos,state))continue;
                if(!state.getCollisionShape(level,pos).isEmpty() || !state.getFluidState().isEmpty())return false;
            }
        }
        return level.getBlockState(spawn.below()).isFaceSturdy(level,spawn.below(),Direction.UP);
    }
}
