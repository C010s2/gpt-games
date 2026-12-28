package io.github.n1ming.iceworld.world;

import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.boss.Bosses;
import io.github.n1ming.iceworld.boss.IceBoss;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;
import org.joml.Vector3f;

import java.util.function.Supplier;

/** The state of each seal belongs to its generated palace. Never trust the held stack alone. */
public final class Ritual {
    public enum Court {
        TUSK("tusk_keep","troll_horn","frost_troll","basalt_keeper",Bosses.TROLL,0x39ffcd,0x65aeff,21,35),
        CROWN("golden_court","royal_decree","ice_emperor","gilt_halberdier",Bosses.EMPEROR,0xffc049,0xff5b41,4,9),
        STAR("sky_sanctum","divine_mirror","snow_goddess","seraph_guard",Bosses.GODDESS,0xb296ff,0x49f7ff,46,22);
        public final String structure,key,legacy,guard;
        public final int color,accent;
        final int radius,height;
        final Supplier<? extends EntityType<? extends IceBoss>> type;
        Court(String structure,String key,String boss,String guard,Supplier<? extends EntityType<? extends IceBoss>> type,
              int color,int accent,int radius,int height) {
            this.structure=structure;this.key=key;this.legacy=boss+"_spawn_egg";this.guard=guard;this.type=type;
            this.color=color;this.accent=accent;this.radius=radius;this.height=height;
        }
        static Court byName(String name) {
            for(Court c:values()) if(c.structure.equals(name)) return c;
            throw new IllegalArgumentException(name);
        }
    }

    private static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,IceWorld.ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES,IceWorld.ID);
    public static final IntegerProperty INDEX=IntegerProperty.create("seal",0,8);
    public static final BooleanProperty ACTIVE=BlockStateProperties.LIT;
    public static final RegistryObject<Block> ALTAR=BLOCKS.register("oath_altar",Altar::new);
    public static final RegistryObject<BlockEntityType<Stone>> STONE=ENTITIES.register("oath_altar",
            ()->BlockEntityType.Builder.of(Stone::new, ALTAR.get()).build(null));
    private static final String LINK="ice_world:seal";
    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ENTITIES.register(bus);
        MinecraftForge.EVENT_BUS.addListener(Ritual::onLeave);
        MinecraftForge.EVENT_BUS.addListener(Ritual::restoreThrone);
    }

    public static final class Stone extends BlockEntity {
        int strikes;
        long deadline;
        public Stone(BlockPos pos,BlockState state){super(STONE.get(),pos,state);}
        @Override public AABB getRenderBoundingBox(){return new AABB(worldPosition).inflate(18,15,18);}
    }

    public static BlockPos node(BlockPos origin,int index) {
        return switch(index) {
            case 0 -> origin.offset(-15,1,-31);
            case 1 -> origin.offset(15,1,-31);
            default -> origin.offset(0,1,-24);
        };
    }
    static BlockState state(Court court,int index) {
        return ALTAR.get().defaultBlockState().setValue(INDEX,3*court.ordinal()+index).setValue(ACTIVE,false);
    }

    private static final class Altar extends Block implements EntityBlock {
        private static final VoxelShape SHAPE=Shapes.or(Block.box(0,0,0,16,4,16),Block.box(2,4,2,14,12,14));
        Altar() {
            super(BlockBehaviour.Properties.of().strength(-1,3600000).noOcclusion()
                    .lightLevel(s->s.getValue(ACTIVE)?15:11).sound(SoundType.AMETHYST)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){ b.add(INDEX,ACTIVE); }
        @Override public BlockEntity newBlockEntity(BlockPos p,BlockState state){return new Stone(p,state);}
        @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return SHAPE;}
        @Override public InteractionResult use(BlockState s,Level l,BlockPos p,Player player,InteractionHand hand,BlockHitResult hit) {
            if (!(l instanceof ServerLevel world)) return InteractionResult.SUCCESS;
            return invoke(world,p,s,player,player.getItemInHand(hand),false);
        }
    }
    private static InteractionResult tell(Player player,String key,Object... args) {
        player.displayClientMessage(Component.translatable("msg.ice_world."+key,args).withStyle(ChatFormatting.AQUA),true);
        return InteractionResult.CONSUME;
    }
    private static DustParticleOptions dust(int rgb,float size) {
        return new DustParticleOptions(new Vector3f((rgb>>16)/255f,((rgb>>8)&255)/255f,(rgb&255)/255f),size);
    }

    public static void trail(ServerLevel world,Player player,BlockPos goal,Court court) {
        Vec3 start=player.position().add(0,.48,0);
        Vec3 d=Vec3.atCenterOf(goal).subtract(start);
        Vec3 front=d.normalize(),side=front.cross(new Vec3(0,1,0)).normalize();
        for(int i=0;i<Math.min(48,d.length()*4);i++){
            Vec3 p=start.add(front.scale(i*.25)).add(side.scale(.32*Math.sin(i*.38))).add(0,.12*Math.cos(i*.38),0);
            world.sendParticles(dust(i%2==0?court.color:court.accent,1.18f),p.x,p.y,p.z,1,0,0,0,0);
        }
    }

    // Pre-1.4 saves only stored the altar link on the entity. Restore the first
    // active encounter without force-loading a structure during chunk loading.
    private static void restoreThrone(net.minecraftforge.event.entity.EntityJoinLevelEvent event) {
        if (!event.loadedFromDisk() || !(event.getEntity() instanceof io.github.n1ming.iceworld.boss.SnowGoddess boss)
                || !(event.getLevel() instanceof ServerLevel level) || !boss.getPersistentData().contains(LINK))return;
        var seat=WinterThrone.get(level);
        if(seat.palace()==null)seat.claim(boss.getUUID(),BlockPos.of(boss.getPersistentData().getLong(LINK)).offset(0,-1,24));
    }

    private static void onLeave(EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof IceBoss boss) || !(event.getLevel() instanceof ServerLevel world)
                || boss.getRemovalReason()==null || !boss.getRemovalReason().shouldDestroy()
                || !boss.getPersistentData().contains(LINK)) return;
        if(boss instanceof io.github.n1ming.iceworld.boss.SnowGoddess)WinterThrone.get(world).release(boss.getUUID());
        BlockPos p=BlockPos.of(boss.getPersistentData().getLong(LINK));
        var state=world.getBlockState(p);
        if(state.is(ALTAR.get())) world.setBlockAndUpdate(p,state.setValue(ACTIVE,false));
    }

    public static void reflect(ServerLevel world,Player player,ItemStack mirror,int elapsed) {
        var origin=Palace.at(world,player.blockPosition(),Court.STAR.structure);
        if(origin==null || !node(origin,2).closerToCenterThan(player.position(),4) || player.getXRot()>-65) {
            player.stopUsingItem();
            tell(player,"starlight");
            return;
        }
        BlockPos focus=node(origin,2);
        if(elapsed>=40) {
            player.stopUsingItem();
            BlockState state=world.getBlockState(focus);
            if(state.is(ALTAR.get()) && state.getValue(INDEX)==8) invoke(world,focus,state,player,mirror,true);
            else tell(player,"false_altar");
            return;
        }
        if(elapsed%2==0) {
            double a=elapsed*Math.PI/10, radius=3-elapsed*.065;
            for(int i=0;i<3;i++,a+=2*Math.PI/3)
                world.sendParticles(dust(i==0?Court.STAR.color:Court.STAR.accent,1.68f),
                        focus.getX()+.5+radius*Math.cos(a),focus.getY()+2+elapsed*.24,focus.getZ()+.5+radius*Math.sin(a),4,.12,.15,.12,0);
            if(elapsed%10==0) world.playSound(null,focus,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,2,.65f+elapsed*.033f);
        }
    }

    private static InteractionResult invoke(ServerLevel world,BlockPos p,BlockState s,Player player,ItemStack offer,boolean reflected) {
        int code=s.getValue(INDEX), index=code%3;
        Court court=Court.values()[code/3];
        if (!world.dimension().equals(SnowWorld.KEY) || player.isSpectator()) return tell(player,"wrong_realm");
        if (world.getDifficulty()==Difficulty.PEACEFUL) return tell(player,"peaceful");
        if (!p.closerToCenterThan(player.position(),6)) return tell(player,"stand_close");
        BlockPos origin=Palace.at(world,p,court.structure);
        if (origin==null || !node(origin,index).equals(p)) return tell(player,"false_altar");
        var key=ForgeRegistries.ITEMS.getValue(IceWorld.id(court.key));
        BlockPos focus=node(origin,2);
        BlockPos spawn=origin.offset(0,1,-53);
        BlockState center=world.getBlockState(focus);
        if(!center.is(ALTAR.get()) || center.getValue(INDEX)!=3*court.ordinal()+2) return tell(player,"false_altar");
        if (center.getValue(ACTIVE) || !world.getEntitiesOfClass(IceBoss.class,new AABB(spawn).inflate(51,69,51),
                e->!e.isRemoved()).isEmpty()) return tell(player,"busy");
        if(index<2 && court!=Court.CROWN) {
            trail(world,player,focus,court);
            return tell(player,court==Court.TUSK?"drum":"starlight");
        }
        if(index==2 && !offer.is(key) && !offer.is(ForgeRegistries.ITEMS.getValue(IceWorld.id(court.legacy))))
            return tell(player,"offering",key.getDescription());
        if (court==Court.TUSK) {
            if(!(world.getBlockEntity(p) instanceof Stone drum))return tell(player,"false_altar");
            long now=world.getGameTime();
            if(now>drum.deadline) drum.strikes=0;
            drum.deadline=now+120;
            drum.strikes=Math.min(3,drum.strikes+1);
            world.playSound(null,p,SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(drum.strikes).get(),SoundSource.BLOCKS,3,.57f+.12f*drum.strikes);
            world.playSound(null,p,SoundEvents.WARDEN_HEARTBEAT,SoundSource.BLOCKS,4,.71f);
            for(int i=0;i<32;i++){
                double angle=i*Math.PI/16;
                world.sendParticles(ParticleTypes.SNOWFLAKE,p.getX()+.5+drum.strikes*Math.cos(angle),p.getY()+.4,
                        p.getZ()+.5+drum.strikes*Math.sin(angle),5,.21,.3,.21,.16);
            }
            if(drum.strikes<3)return tell(player,"beat",drum.strikes);
        } else if (court==Court.CROWN) {
            var west=node(origin,0);var east=node(origin,1);
            var sword=world.getBlockState(west);var bow=world.getBlockState(east);
            if(!sword.is(ALTAR.get()) || sword.getValue(INDEX)!=3 || !bow.is(ALTAR.get()) || bow.getValue(INDEX)!=4)
                return tell(player,"false_altar");
            if(index<2) {
                if(index==0 && !offer.is(net.minecraft.tags.ItemTags.SWORDS) && !(offer.getItem() instanceof net.minecraft.world.item.SwordItem))
                    return tell(player,"blade");
                if(index==1 && !(offer.getItem() instanceof net.minecraft.world.item.BowItem))return tell(player,"archer");
                world.setBlockAndUpdate(p,s.setValue(ACTIVE,true));
                world.playSound(null,p,index==0?SoundEvents.ANVIL_USE:SoundEvents.ARROW_SHOOT,SoundSource.BLOCKS,2,1.12f);
                world.sendParticles(ParticleTypes.WAX_ON,p.getX()+.5,p.getY()+1.5,p.getZ()+.5,54,.48,1,.48,.04);
                boolean ready=(index==0?bow:sword).getValue(ACTIVE);
                trail(world,player,ready?focus:node(origin,1-index),court);
                return tell(player,ready?"paired":index==0?"archer":"blade");
            }
            if(!sword.getValue(ACTIVE) || !bow.getValue(ACTIVE)) {
                trail(world,player,sword.getValue(ACTIVE)?east:west,court);
                return tell(player,"duel");
            }
        } else if (!reflected) return tell(player,"starlight");
        if (court==Court.STAR && WinterThrone.get(world).palace()!=null)return tell(player,"unique");
        if (!world.isPositionEntityTicking(spawn)) return tell(player,"loading");
        if (!clear(world,spawn,court)) return tell(player,"no_site");
        IceBoss boss=court.type.get().create(world);
        if (boss==null) return tell(player,"no_site");
        boss.moveTo(spawn.getX()+.5,spawn.getY()+.08,spawn.getZ()+.5,0,0);
        boss.bindToHall(spawn);
        boss.getPersistentData().putLong(LINK,focus.asLong());
        boss.beginArrival();
        if (!world.noCollision(boss) || !world.getEntitiesOfClass(Player.class,boss.getBoundingBox(),e->!e.isSpectator()).isEmpty()
                || !world.addFreshEntity(boss)) return tell(player,"no_site");
        if(court==Court.STAR)WinterThrone.get(world).claim(boss.getUUID(),origin);
        world.setBlockAndUpdate(focus,center.setValue(ACTIVE,true));
        if (!player.isCreative()) offer.shrink(1);
        if (court==Court.TUSK) {
            if(world.getBlockEntity(focus) instanceof Stone drum)drum.strikes=0;
            for(int i=0;i<=29;i++)
                world.sendParticles(ParticleTypes.CLOUD,focus.getX()+.5+Math.sin(i),focus.getY()+.3,focus.getZ()+.5-i,8,.6,.18,.4,.14);
        } else if (court==Court.CROWN) {
            for(int i=0;i<2;i++){
                BlockPos side=node(origin,i);
                world.setBlockAndUpdate(side,state(court,i));
                Vec3 a=Vec3.atCenterOf(side),d=Vec3.atBottomCenterOf(spawn).subtract(a);
                for (int t=0;t<=32;t++) {
                    Vec3 at=a.add(d.scale(t/32d)).add(0,1+Math.sin(t*Math.PI/32)*6,0);
                    world.sendParticles(dust(i==0?court.color:court.accent,1.9f),at.x,at.y,at.z,3,.16,.16,.16,.04);
                }
            }
        } else {
            world.playSound(null,focus,SoundEvents.BEACON_ACTIVATE,SoundSource.BLOCKS,3,1.37f);
            for(int y=1;y<42;y++)world.sendParticles(ParticleTypes.END_ROD,focus.getX()+.5,focus.getY()+y,focus.getZ()+.5,6,.2,.4,.2,.05);
        }
        return tell(player,"awake",boss.getName());
    }
    // Reserve the transformed silhouette as well as the initial collision box. Never destroy builds.
    private static boolean clear(ServerLevel level,BlockPos start,Court court) {
        var cursor=new BlockPos.MutableBlockPos();
        int r=court.radius;
        for(int dx=-r;dx<=r;dx++) for(int dz=-r;dz<=r;dz++){
            if(dx*dx+dz*dz>r*r)continue;
            int x=start.getX()+dx,z=start.getZ()+dz;
            var chunk=level.getChunk(x>>4,z>>4);
            for(int y=start.getY();y<start.getY()+court.height;y++){
                cursor.set(x,y,z);
                var block=chunk.getBlockState(cursor);
                if (block.isAir() || block.is(ALTAR.get()) || block.is(Blocks.SNOW) && block.getValue(SnowLayerBlock.LAYERS)==1) continue;
                if (court==Court.TUSK && BattleDebris.RIDGE.permits(level,start,cursor,block)) continue;
                if (!block.getCollisionShape(level,cursor).isEmpty() || !block.getFluidState().isEmpty()) return false;
            }
        }
        return level.getBlockState(start.below()).isFaceSturdy(level,start.below(),net.minecraft.core.Direction.UP);
    }
    private Ritual(){}
}
