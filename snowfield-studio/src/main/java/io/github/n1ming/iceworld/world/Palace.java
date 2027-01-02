package io.github.n1ming.iceworld.world;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.n1ming.iceworld.IceWorld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.*;

import java.io.*;
import java.nio.file.Files;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Real structure starts shared by worldgen, /locate, challenge items and saved worlds. */
public final class Palace extends Structure {
    private static final com.mojang.serialization.MapCodec<Palace> CODEC = RecordCodecBuilder.mapCodec(builder ->
            builder.group(settingsCodec(builder), Codec.STRING.fieldOf("style").forGetter(p -> p.style))
                    .apply(builder, Palace::new));
    private static final DeferredRegister<StructureType<?>> TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, IceWorld.ID);
    private static final DeferredRegister<StructurePieceType> PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, IceWorld.ID);
    private static final Supplier<StructureType<Palace>> TYPE = TYPES.register("palace", () -> () -> CODEC);
    private static final Supplier<StructurePieceType> PIECE =
            PIECES.register("palace", () -> (ctx, tag) -> new Hall(tag));

    private final String style;
    public Palace(StructureSettings settings, String style) {
        super(settings);
        this.style = style;
    }
    public static void register(IEventBus bus) {
        CitadelRooms.register();
        TYPES.register(bus);
        PIECES.register(bus);
    }

    @Override public StructureType<?> type() { return TYPE.get(); }

    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        int[] sample=new int[25];
        int cursor=0;
        for (int dx=-2; dx<=2; dx++) for (int dz=-2; dz<=2; dz++) {
            int h = context.chunkGenerator().getBaseHeight(chunk.getMiddleBlockX()+dx*43, chunk.getMiddleBlockZ()+dz*47,
                    Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            sample[cursor++]=h;
        }
        java.util.Arrays.sort(sample);
        // Blend the median with the lower quartile; a lone ridge should never lift the whole keep.
        int ground = (sample[12]*2+sample[6])/3;
        int floor = style.equals("sky_sanctum") ? Math.min(209, Math.max(173,sample[24]+59))
                : Math.min(182,Math.max(63,ground));
        BlockPos anchor = chunk.getMiddleBlockPosition(floor);
        return Optional.of(new GenerationStub(anchor, pieces -> pieces.addPiece(new Hall(style,anchor))));
    }

    /** Reject replicas in other chunks and the smaller, pre-1.2 keeps. */
    public static BlockPos at(ServerLevel level, BlockPos pos, String style) {
        var key = ResourceKey.create(Registries.STRUCTURE, IceWorld.id(style));
        var start = level.structureManager().getStructureWithPieceAt(pos,level.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(key));
        if (!start.isValid()) return null;
        for (var piece : start.getPieces()) if (piece instanceof Hall h && h.citadel) return h.origin;
        return null;
    }

    public static BlockPos locate(ServerLevel level, BlockPos from, String style) {
        var key = ResourceKey.create(Registries.STRUCTURE, IceWorld.id(style));
        var holder = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(key);
        if (holder.isEmpty()) return null;
        var match = level.getChunkSource().getGenerator().findNearestMapStructure(
                level, HolderSet.direct(holder.get()), from, 8, false);
        if (match == null) return null;
        ChunkPos pos = new ChunkPos(match.getFirst());
        var start = level.getChunk(pos.x,pos.z).getStartForStructure(holder.get().value());
        if (start != null && start.isValid()) {
            for (var piece : start.getPieces()) if (piece instanceof Hall h && h.terraced) return h.origin;
        }
        // An older palace may be the closest match. Skip existing legacy starts on upgraded saves.
        var placement = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET)
                .getOrThrow(ResourceKey.create(Registries.STRUCTURE_SET,IceWorld.id("palaces"))).placement();
        if (placement instanceof net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement spread) {
            ChunkPos c = new ChunkPos(from);
            for (int r=0;r<=5;r++) for (int dx=-r;dx<=r;dx++) for (int dz=-r;dz<=r;dz++) {
                if (Math.max(Math.abs(dx),Math.abs(dz))!=r) continue;
                var candidate=spread.getPotentialStructureChunk(level.getSeed(),c.x+dx*spread.spacing(),c.z+dz*spread.spacing());
                var next=level.getChunk(candidate.x,candidate.z,net.minecraft.world.level.chunk.status.ChunkStatus.STRUCTURE_STARTS)
                        .getStartForStructure(holder.get().value());
                if(next!=null && next.isValid()) for (var piece : next.getPieces())
                    if (piece instanceof Hall h && h.terraced) return h.origin;
            }
        }
        return null;
    }

    private record Column(int x, int z, byte[] ys, BlockState[] states) {}
    private static final Map<String,Map<Integer,java.util.List<Column>>> PLANS = new ConcurrentHashMap<>();

    private static Map<Integer,java.util.List<Column>> readPlan(String name) {
        var file = ModList.get().getModFileById(IceWorld.ID).getFile()
                .findResource("data","ice_world","palaces").resolve(name+".plan");
        try (var in = new DataInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
            BlockState[] palette = new BlockState[in.readUnsignedByte()];
            for (int i=0; i<palette.length; i++) {
                var id = ResourceLocation.parse(in.readUTF());
                if (!net.minecraft.core.registries.BuiltInRegistries.BLOCK.containsKey(id)) throw new IOException("Unknown block " + id);
                palette[i] = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(id).defaultBlockState();
            }
            var columns = new java.util.HashMap<Integer,java.util.List<Column>>();
            int total=in.readUnsignedShort();
            for (int n=0; n<total; n++) {
                int x=in.readByte(), z=in.readByte(), count=in.readUnsignedByte();
                byte[] ys = new byte[count];
                BlockState[] states = new BlockState[count];
                for (int j=0; j<count; j++) {
                    ys[j]=in.readByte();
                    states[j]=palette[in.readUnsignedByte()];
                }
                columns.computeIfAbsent(((x+8)>>4)*32 + ((z+8)>>4), k->new java.util.ArrayList<>()).add(new Column(x,z,ys,states));
            }
            return columns;
        } catch (IOException ex) {
            throw new UncheckedIOException("Cannot load palace " + name,ex);
        }
    }

    private static final class Hall extends StructurePiece {
        private final BlockPos origin;
        private final String style;

        private final boolean citadel,terraced;

        Hall(String style, BlockPos origin) {
            super(PIECE.get(), 0, new BoundingBox(origin.getX()-108,origin.getY()-64,origin.getZ()-119,
                    origin.getX()+108,origin.getY()+100,origin.getZ()+119));
            this.style=style;
            this.origin=origin;
            citadel=terraced=true;
        }
        Hall(CompoundTag tag) {
            super(PIECE.get(),tag);
            origin=BlockPos.of(tag.getLong("Center"));
            style=tag.getString("Style");
            citadel=tag.getBoolean("Citadel");
            terraced=tag.getBoolean("Terraced");
        }
        @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            tag.putString("Style",style);
            tag.putBoolean("Citadel",citadel);
            tag.putBoolean("Terraced",terraced);
            tag.putLong("Center",origin.asLong());
        }

        @Override public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                                          RandomSource random, BoundingBox clip, ChunkPos chunk, BlockPos ref) {
            boolean sky=style.equals("sky_sanctum");
            int floor=origin.getY();
            var cursor = new BlockPos.MutableBlockPos();
            // Each chunk writes only its own columns. No lookups into adjacent chunks in the generation thread.
            int index = (chunk.x - (origin.getX()>>4))*32 + chunk.z - (origin.getZ()>>4);
            var plan = PLANS.computeIfAbsent(terraced ? style : (citadel ? "v12/" : "legacy/")+style, Palace::readPlan);
            if (terraced && !sky) blendBanks(level,clip);
            for (Column col : plan.getOrDefault(index, java.util.List.of())) {
                int x=origin.getX()+col.x, z=origin.getZ()+col.z;
                if (!clip.isInside(x,floor,z)) continue;
                int base=floor+col.ys[0];
                if (!sky && col.ys[0]<=0) {
                    int surface=level.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z);
                    boolean edge = Math.abs(col.x)>=31 || Math.abs(col.z)>=31;
                    int buttress=Math.floorMod(col.x+col.z,9);
                    for (int y=Math.max(surface-1, floor-63); y<base; y++) {
                        var state = edge ? ((y-floor)%6==0 ? SnowWorld.FROST_BRICKS : SnowWorld.NIGHT_BRICKS)
                                : SnowWorld.FROSTSTONE;
                        var support = state.get().defaultBlockState();
                        if(terraced && y<base-3) {
                            support=buttress<=1 ? SnowWorld.FROST_BRICKS.get().defaultBlockState()
                                    : y<base-6 ? Blocks.PACKED_ICE.defaultBlockState() : SnowWorld.FROSTSTONE.get().defaultBlockState();
                        }
                        level.setBlock(cursor.set(x,y,z),support,2);
                    }
                    int clear = col.z>=(citadel?103:33) && col.ys[0]<0 ? base : floor;
                    // The outermost steps merge into hills instead of cutting trenches.
                    if (col.z>(citadel?103:36) && base+2<surface) continue;
                    for (int y=clear+1; y<surface && y<floor+62; y++)
                        level.setBlock(cursor.set(x,y,z),Blocks.AIR.defaultBlockState(),2);
                }
                for (int j=0; j<col.ys.length; j++) {
                    cursor.set(x,floor+col.ys[j],z);
                    var block=col.states[j];
                    if (block.is(Blocks.CHEST)) {
                        level.setBlock(cursor,block.setValue(ChestBlock.FACING,Direction.SOUTH),2);
                        net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(level,random,cursor.immutable(),
                                net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,IceWorld.id("chests/"+style)));
                    } else level.setBlock(cursor,block,2);
                }
            }
            if (!citadel) return;
            if(terraced) CitadelRooms.populate(level,clip,origin,style,random);
            var court=Ritual.Court.byName(style);
            for (int side : new int[]{-1,1}) {
                for (int dz : new int[]{70,32}) {
                    for (int dx : new int[]{32,60}) {
                        var pos = origin.offset(side*dx,1,dz);
                        if (!clip.isInside(pos)) continue;
                        level.setBlock(pos,Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING,Direction.SOUTH),2);
                        net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(level,random,pos,net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,IceWorld.id("chests/"+style)));
                    }
                    spawn(level,clip,court.guard,20*side,dz);
                }
                spawn(level,clip,court.guard,45*side,32);
                for (int dz : new int[]{82,49,6}) spawn(level,clip,court.guard,6*side,dz);
            }
            for(int i=terraced && court!=Ritual.Court.CROWN ? 2 : 0;i<3;i++) {
                var pos=Ritual.node(origin,i);
                if(clip.isInside(pos)) level.setBlock(pos,Ritual.state(court,i),2);
            }
        }

        // The clipped snow apron continues the edge of tools/palaces.py:apron.
        // Interpolate against this column's unmodified terrain, with no cross-chunk reads.
        private void blendBanks(WorldGenLevel level, BoundingBox clip) {
            var pos=new BlockPos.MutableBlockPos();
            int floor=origin.getY();
            for(int x=clip.minX();x<=clip.maxX();x++) for(int z=clip.minZ();z<=clip.maxZ();z++){
                int dx=Math.abs(x-origin.getX()),dz=z-origin.getZ();
                if(dx>108 || dz>119 || dz< -119 || (dz>=103 && dx<=9))continue;
                int edge=Math.max(dx-81,Math.max(dz-103,-dz-118));
                edge=Math.max(edge,(int)Math.ceil((dx+Math.max(0,Math.max(dz-91,-dz-100))-89)*.707));
                if(edge<=0 || edge>=22)continue;
                int surface=level.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z)-1;
                double span=dz>=103 ? 16 : 18+2*Math.sin(.12*x+.065*z)+1.5*Math.cos(.19*z);
                double d=Math.min(1,edge/span);
                double w=1-d*d*(3-2*d);
                if(d>=1)continue;
                int target=surface+(int)Math.round((floor-1-surface)*w);
                if(target==surface)continue;
                if(target<surface) {
                    for(int y=target+1;y<=surface;y++) level.setBlock(pos.set(x,y,z),Blocks.AIR.defaultBlockState(),2);
                } else {
                    for(int y=surface;y<target;y++) level.setBlock(pos.set(x,y,z),
                            y<target-2?SnowWorld.FROSTSTONE.get().defaultBlockState():Blocks.PACKED_ICE.defaultBlockState(),2);
                }
                level.setBlock(pos.set(x,target,z),Blocks.SNOW_BLOCK.defaultBlockState(),2);
            }
        }

        private void spawn(WorldGenLevel world, BoundingBox clip, String id, int dx, int dz) {
            BlockPos pos=origin.offset(dx,1,dz);
            if (!clip.isInside(pos)) return;
            var type=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(IceWorld.id(id));
            if (type==null || !(type.create(world.getLevel()) instanceof Mob mob)) return;
            mob.moveTo(pos.getX()+.5,pos.getY()+.08,pos.getZ()+.5,0,0);
            mob.setPersistenceRequired();
            mob.restrictTo(pos,20);
            world.addFreshEntity(mob);
        }
    }
}
