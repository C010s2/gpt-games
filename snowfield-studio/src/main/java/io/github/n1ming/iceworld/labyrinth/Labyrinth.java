package io.github.n1ming.iceworld.labyrinth;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.world.SnowWorld;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.*;
import java.io.*;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Two-storey mazes sharing a structure set with the old citadels. */
public final class Labyrinth extends Structure {
    enum Order {
        FIRE("cinder_bastion","cinder_scale","cinder_wyrm","slag_shaman",Blocks.CHISELED_POLISHED_BLACKSTONE),
        BELL("bell_abbey","bell_clapper","bell_warden","vermilion_archer",Blocks.CHISELED_DEEPSLATE),
        THORN("thorn_manor","thorn_bud","thorn_matron","shard_hound",Blocks.CHISELED_SANDSTONE),
        PRISM("prism_nest","prism_lens","prism_weaver","shard_spider",Blocks.CHISELED_QUARTZ_BLOCK);
        final String site,key,warden,guard;
        final Block altar;
        Order(String site,String key,String warden,String guard,Block altar){
            this.site=site;this.key=key;this.warden=warden;this.guard=guard;this.altar=altar;
        }
        static Order find(String name){
            return Arrays.stream(values()).filter(o->o.site.equals(name)).findFirst().orElseThrow();
        }
    }
    private static final com.mojang.serialization.MapCodec<Labyrinth> CODEC=RecordCodecBuilder.mapCodec(b->b.group(settingsCodec(b),
            Codec.STRING.fieldOf("style").forGetter(p->p.order.site)).apply(b,Labyrinth::new));
    private static final DeferredRegister<StructureType<?>> TYPES=DeferredRegister.create(Registries.STRUCTURE_TYPE,IceWorld.ID);
    private static final DeferredRegister<StructurePieceType> PIECES=DeferredRegister.create(Registries.STRUCTURE_PIECE,IceWorld.ID);
    private static final Supplier<StructureType<Labyrinth>> TYPE=TYPES.register("labyrinth",()->()->CODEC);
    private static final Supplier<StructurePieceType> PIECE=PIECES.register("labyrinth",()->(ctx,tag)->new Rooms(tag));
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ITEM,IceWorld.ID);
    public static final List<Supplier<Item>> KEYS=Arrays.stream(Order.values())
            .<Supplier<Item>>map(o->ITEMS.<Item>register(o.key,()->new SealKey(o))).toList();
    private final Order order;
    private Labyrinth(StructureSettings settings,String style){super(settings);order=Order.find(style);}
    public static void register(IEventBus bus){
        TYPES.register(bus);PIECES.register(bus);ITEMS.register(bus);
        NeoForge.EVENT_BUS.addListener(SealKey::finish);
    }
    @Override public StructureType<?> type(){return TYPE.get();}
    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext c){
        ChunkPos chunk=c.chunkPos();
        int[] sample=new int[25];int next=0;
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)
            sample[next++]=c.chunkGenerator().getBaseHeight(chunk.getMiddleBlockX()+x*36,chunk.getMiddleBlockZ()+z*42,
                    Heightmap.Types.WORLD_SURFACE_WG,c.heightAccessor(),c.randomState());
        Arrays.sort(sample);
        int ground=Math.max(64,Math.min(180,(2*sample[12]+sample[7])/3));
        // Heights are in the snowfield's [-64,320) build range. The forge keeps
        // an intact cap below sea level, the silk islands float clear of the ridges.
        int floor=switch(order){
            case FIRE -> 6;
            case PRISM -> Math.min(211,Math.max(177,sample[24]+65));
            default -> ground;
        };
        int mouth=order==Order.FIRE?c.chunkGenerator().getBaseHeight(chunk.getMiddleBlockX()+5,chunk.getMiddleBlockZ()+106,
                Heightmap.Types.WORLD_SURFACE_WG,c.heightAccessor(),c.randomState()):ground;
        int flight=order==Order.FIRE?Math.max(15,Math.min(41,(mouth-floor+2)/4)):0;
        var origin=chunk.getMiddleBlockPosition(floor);
        return Optional.of(new GenerationStub(origin,parts->parts.addPiece(new Rooms(origin,order,flight))));
    }
    static BlockPos center(ServerLevel level,BlockPos pos,Order order,boolean locate){
        var key=ResourceKey.create(Registries.STRUCTURE,IceWorld.id(order.site));
        var start=level.structureManager().getStructureWithPieceAt(pos,level.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(key));
        if(!start.isValid() && locate){
            var holder=level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(key);
            var nearest=level.getChunkSource().getGenerator().findNearestMapStructure(level,HolderSet.direct(holder),pos,8,false);
            if(nearest==null)return null;
            ChunkPos chunk=new ChunkPos(nearest.getFirst());
            start=level.getChunk(chunk.x,chunk.z).getStartForStructure(holder.value());
        }
        if(start!=null && start.isValid())
            for(var p:start.getPieces())if(p instanceof Rooms rooms && rooms.order==order){
                // Standing above a buried hall or below a sky island is not entering it.
                if (!locate && (rooms.flight>0 && pos.getY()>rooms.origin.getY()+48
                        || order==Order.PRISM && pos.getY()<rooms.origin.getY()-2))return null;
                return rooms.origin;
            }
        return null;
    }

    // Each plan holds one byte pair per voxel. Only read the columns in the current chunk.
    private record Column(int x,int z,byte[] voxels){}
    private record Plan(BlockState[] blocks,Map<Integer,List<Column>> slices,List<BlockPos> guards){}
    private static final Map<Order,Plan> PLANS=new ConcurrentHashMap<>();
    private static Plan load(Order order){
        var file=ModList.get().getModFileById(IceWorld.ID).getFile().findResource("data",IceWorld.ID,"labyrinth",order.site+".lab");
        try(var in=new DataInputStream(new BufferedInputStream(Files.newInputStream(file)))){
            var palette=new BlockState[in.readUnsignedByte()];
            for(int i=0;i<palette.length;i++){
                var id=ResourceLocation.parse(in.readUTF());
                if(!net.minecraft.core.registries.BuiltInRegistries.BLOCK.containsKey(id))throw new IOException("Unknown block "+id);
                var state=net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(id).defaultBlockState();
                // Hedges and woven flower canopies are structural; never decay them.
                palette[i]=state.getBlock() instanceof LeavesBlock?state.setValue(LeavesBlock.PERSISTENT,true):state;
            }
            var slices=new HashMap<Integer,List<Column>>();
            for(int n=in.readUnsignedShort();n>0;n--){
                int x=in.readByte(),z=in.readByte();
                var bytes=new byte[in.readUnsignedByte()*2];in.readFully(bytes);
                slices.computeIfAbsent(((x+8)>>4)*32+((z+8)>>4),k->new ArrayList<>()).add(new Column(x,z,bytes));
            }
            var guards=new ArrayList<BlockPos>();
            for(int n=in.readUnsignedByte();n>0;n--)guards.add(new BlockPos(in.readByte(),in.readByte(),in.readByte()));
            return new Plan(palette,slices,guards);
        }catch(IOException e){throw new UncheckedIOException("Bad labyrinth "+order.site,e);}
    }
    private static final class Rooms extends StructurePiece {
        final BlockPos origin;
        final Order order;
        final int flight;
        Rooms(BlockPos p,Order order,int flight){
            super(PIECE.get(),0,new BoundingBox(p.getX()-99,p.getY()-64,p.getZ()-109,
                    p.getX()+99,p.getY()+Math.max(90,flight*4+28),p.getZ()+119));
            this.origin=p;this.order=order;this.flight=flight;
        }
        Rooms(CompoundTag tag){
            super(PIECE.get(),tag);
            origin=BlockPos.of(tag.getLong("Center"));order=Order.find(tag.getString("Style"));
            flight=Math.min(41,Math.max(0,tag.getInt("Flights")));
        }
        @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context,CompoundTag tag){
            tag.putString("Style",order.site);tag.putLong("Center",origin.asLong());tag.putInt("Flights",flight);
        }
        private static void place(WorldGenLevel level,BlockPos.MutableBlockPos p,int x,int y,int z,Block block) {
            level.setBlock(p.set(x,y,z),block.defaultBlockState(),2);
        }
        private void mineHead(WorldGenLevel world,BoundingBox clip,BlockPos.MutableBlockPos p) {
            // Four broad switchbacks always land on the west side, no matter
            // how deep the shaft has to be. Work only on this chunk's columns.
            int bottom=origin.getY(),surface=bottom+4*flight;
            Block dark=Blocks.POLISHED_BLACKSTONE_BRICKS,copper=Blocks.WAXED_CUT_COPPER;
            Block brick=Blocks.RED_NETHER_BRICKS,lamp=Blocks.SHROOMLIGHT;
            int end=flight+8;
            for(int x=clip.minX();x<=clip.maxX();x++)for(int z=clip.minZ();z<=clip.maxZ();z++){
                int u=x-origin.getX(),v=z-origin.getZ();
                int edge=Math.max(Math.max(-3-u,u-end),Math.max(99-v,v-113));
                if(edge>6)continue;
                int terrain=world.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z)-1;
                int y=surface+(int)Math.round((terrain-surface)*Math.max(0,edge-1)/6.);
                for(int h=terrain;h>y;h--)place(world,p,x,h,z,Blocks.AIR);
                if(edge>0){
                    for(int h=terrain;h<y;h++)place(world,p,x,h,z,dark);
                    place(world,p,x,y,z,edge==1?dark:Blocks.SNOW_BLOCK);
                    continue;
                }
                boolean door=Math.abs(u)<=2 && v==99;
                boolean landing=u<=2 || u>=flight+3;
                boolean core=!landing && v>=105 && v<=107;
                boolean column=(u==-3 || u==end) && (v==99 || v==113);
                boolean baluster=u==-3 && (v==105 || v==107) || u==2 && (v==105 || v==107);
                for(int h=bottom;h<surface;h++){
                    int k=h-bottom;
                    boolean stripe=k%flight==1 || k%flight==8;
                    Block b=Blocks.AIR;
                    if(edge==0 || core) {
                        b=door && k>=1 && k<=7?Blocks.AIR:
                                stripe?copper:k%6==3 && (u%4==0 || v%4==0)?lamp:k%3==0?brick:dark;
                    } else if(landing) {
                        if(k%(2*flight)==(u<=2?0:flight))b=copper;
                    } else {
                        int rise=v<105?u-2:2*flight+3-u;
                        if(k>0 && k%(2*flight)==rise%(2*flight)){
                            var step=Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState()
                                    .setValue(StairBlock.FACING,v<105?Direction.EAST:Direction.WEST);
                            world.setBlock(p.set(x,h,z),step,2);
                            continue;
                        }
                        if((k+1)%(2*flight)==rise%(2*flight))b=dark;
                    }
                    place(world,p,x,h,z,b);
                }
                // Only the top flight opens to the surface. Do not cap its headroom.
                boolean opening=v>=108 && v<=112 && u>=3 && u<=7;
                if(opening && u==3)world.setBlock(p.set(x,surface,z),
                        Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.WEST),2);
                else place(world,p,x,surface,z,opening?Blocks.AIR:edge==0?copper:dark);
                if(column || baluster || u==8 && (v==107 || v==113) || u==2 && v==113) {
                    int top=column?20:8;
                    for(int k=1;k<=top;k++)place(world,p,x,surface+k,z,k%6==0?lamp:k%4==0?copper:brick);
                }
                if(u>=2 && u<=8 && v>=107 && v<=113) {
                    int h=surface+9-Math.abs(110-v);
                    place(world,p,x,h,z,u%2==0?copper:brick);
                    if(v==110 && u%3==0)place(world,p,x,h-1,z,lamp);
                    if((v==107||v==113) && u>=3)place(world,p,x,surface+1,z,Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
                    if(u==8 && v>=108 && v<=112)for(int k=1;k<=6;k++)place(world,p,x,surface+k,z,brick);
                }
                if(v==99 || v==113){
                    int k=surface+20;
                    place(world,p,x,k,z,copper);
                    if(Math.floorMod(u,6)==1){
                        for(int h=k-5;h<k;h++)place(world,p,x,h,z,Blocks.CHAIN);
                        place(world,p,x,k-6,z,lamp);
                    }
                }
            }
        }
        @Override public void postProcess(WorldGenLevel level,StructureManager manager,ChunkGenerator generator,
                RandomSource rng,BoundingBox clip,ChunkPos chunk,BlockPos reference){
            var plan=PLANS.computeIfAbsent(order,Labyrinth::load);
            int floor=origin.getY();
            var cursor=new BlockPos.MutableBlockPos();
            if(flight>0)mineHead(level,clip,cursor);
            else if(order!=Order.PRISM || floor<170)gradeGround(level,clip,cursor);
            int index=(chunk.x-(origin.getX()>>4))*32+chunk.z-(origin.getZ()>>4);
            for(var col:plan.slices.getOrDefault(index,List.of())){
                int x=origin.getX()+col.x,z=origin.getZ()+col.z;
                if(flight>0) {
                    // Columns are sorted by height. Carve under the roof, never
                    // through it, leaving the snow and natural stone above undisturbed.
                    int top=floor+col.voxels[col.voxels.length-2];
                    for(int h=floor+col.voxels[0]+1;h<top;h++)
                        level.setBlock(cursor.set(x,h,z),Blocks.AIR.defaultBlockState(),2);
                }
                for(int n=0;n<col.voxels.length;n+=2){
                    cursor.set(x,floor+col.voxels[n],z);
                    BlockState state=plan.blocks[col.voxels[n+1]&255];
                    if(state.is(Blocks.CHEST)){
                        level.setBlock(cursor,state.setValue(ChestBlock.FACING,Direction.SOUTH),2);
                        net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(level,rng,cursor.immutable(),net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,IceWorld.id("chests/"+order.site)));
                    }else level.setBlock(cursor,state,2);
                }
            }
            var type=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(IceWorld.id(order.guard));
            for(var off:plan.guards){
                var p=origin.offset(off);
                if(!clip.isInside(p) || type==null || !(type.create(level.getLevel()) instanceof Mob mob))continue;
                mob.moveTo(p.getX()+.5,p.getY()+.08,p.getZ()+.5,0,0);
                mob.setPersistenceRequired();mob.restrictTo(p,14);level.addFreshEntity(mob);
            }
        }
        private void gradeGround(WorldGenLevel level,BoundingBox clip,BlockPos.MutableBlockPos cursor) {
            int floor=origin.getY();
            for(int x=clip.minX();x<=clip.maxX();x++)for(int z=clip.minZ();z<=clip.maxZ();z++){
                int dx=Math.abs(x-origin.getX()),dz=z-origin.getZ();
                int edge=Math.max(dx-78,Math.max(-90-dz,dz-86));
                if(dz>86)edge=Math.min(edge,Math.max(dx-23,dz-100));
                if(edge>18)continue;
                int terrain=level.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z)-1;
                double t=Math.max(0,edge)/19.0;
                int y=(int)Math.round(floor+(terrain-floor)*t*t*(3-2*t));
                for(int k=terrain;k>y;k--)level.setBlock(cursor.set(x,k,z),Blocks.AIR.defaultBlockState(),2);
                for(int k=terrain;k<y;k++)level.setBlock(cursor.set(x,k,z),SnowWorld.FROSTSTONE.get().defaultBlockState(),2);
                if(edge>0 || dz>86)level.setBlock(cursor.set(x,y,z),Blocks.SNOW_BLOCK.defaultBlockState(),2);
            }
        }
    }
}
