package test.icefield;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraftforge.common.util.FakePlayer;
import com.mojang.authlib.GameProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;

@Mod("ice_check")
@GameTestHolder("ice_check")
@PrefixGameTestTemplate(false)
public class Probe {
    static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath("ice_world", name);
    }
    static ServerLevel snow(GameTestHelper test) {
        ServerLevel world = test.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,id("snowfield")));
        test.assertTrue(world != null,"Snowfield dimension missing");
        return world;
    }
    static Mob mob(GameTestHelper test, ServerLevel world, String name) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(id(name));
        test.assertTrue(type != null, "Missing entity "+name);
        Mob mob = (Mob) type.create(world);
        test.assertTrue(mob != null && mob.getMaxHealth()>0,"Missing attributes for "+name);
        mob.moveTo(3.5,176,2.5,0,0);
        return mob;
    }
    @GameTest(templateNamespace="ice_check")
    public static void projectiles(GameTestHelper test) {
        test.runAfterDelay(37,()->{
        ServerLevel world = snow(test);
        var ice = ForgeRegistries.MOB_EFFECTS.getValue(id("frostbite"));
        var root = ForgeRegistries.MOB_EFFECTS.getValue(id("rooted"));
        var target = EntityType.VILLAGER.create(world);
        target.moveTo(13.5,186,12.5,0,0);
        world.addFreshEntity(target);
        try {
            Mob emperor=mob(test,world,"ice_emperor");
            emperor.moveTo(1.5,186,12.5,0,0);
            emperor.setTarget(target);
            emperor.tick();
            var arrows = world.getEntitiesOfClass(Arrow.class,emperor.getBoundingBox().inflate(3));
            test.assertTrue(!arrows.isEmpty(),"No imperial arrow");
            Arrow arrow = arrows.get(0);
            for(int i=0;i<10 && !arrow.isRemoved();i++)arrow.tick();
            test.assertTrue(target.hasEffect(root) && target.hasEffect(ice) && target.hasEffect(MobEffects.WEAKNESS),
                "Imperial arrow missed or failed to apply effects to target");
            var before=target.position();
            target.setPos(before.x+1,before.y,before.z);
            var hp=target.getHealth();
            target.tick();
            test.assertTrue(target.position().distanceTo(before)<.3,"Frozen target displaced");
            test.assertTrue(target.getHealth()<hp,"Frostbite did not deal extra damage after arrow");
            System.out.println("ICE_PROBE arrow hits, root anchored, frost damage "+hp+" -> "+target.getHealth());
        } finally {
            target.discard();
        }
        // Use the actual bow release pipeline with ammunition, then tick the projectile into a target.
        ServerPlayer archer=survivor(world);
        archer.moveTo(6.5,250,2.5,0,0);
        var bow=stack("crystal_bow");
        archer.setItemInHand(InteractionHand.MAIN_HAND,bow);
        archer.getInventory().setItem(9,new ItemStack(net.minecraft.world.item.Items.ARROW,16));
        for (boolean full : new boolean[]{false,true}) {
            var victim=EntityType.ZOMBIE.create(world);
            var near=EntityType.ZOMBIE.create(world);
            var far=EntityType.ZOMBIE.create(world);
            var pet=EntityType.COW.create(world);
            victim.moveTo(6.5,250,8.5,0,0);near.moveTo(8.5,250,8.5,0,0);
            far.moveTo(11.5,250,8.5,0,0);pet.moveTo(5,250,8.5,0,0);
            for(var e:List.of(victim,near,far,pet))world.addFreshEntity(e);
            try {
                bow.releaseUsing(world,archer,bow.getUseDuration()-(full?22:13));
                var shots=world.getEntitiesOfClass(Arrow.class,archer.getBoundingBox().inflate(3),a->a.getOwner()==archer);
                test.assertTrue(shots.size()==1,"Bow failed to fire");
                Arrow shot=shots.get(0);
                shot.setDeltaMovement(0,0,full?3:1.4);
                for(int t=0;t<9 && !shot.isRemoved();t++)shot.tick();
                test.assertTrue(victim.hasEffect(root)&&victim.hasEffect(ice),"Crystal bow lost direct effects");
                test.assertTrue(full==(near.hasEffect(root)&&near.hasEffect(ice)&&near.getHealth()<near.getMaxHealth()),"Nova condition");
                test.assertTrue(far.getHealth()==far.getMaxHealth() && pet.getHealth()==pet.getMaxHealth(),"Nova exceeded range or hurt animal");
                shot.discard();
            } finally { for(var e:List.of(victim,near,far,pet))e.discard(); }
        }
        System.out.println("ICE_PROBE player bow: direct freeze, charged nova only, bystanders protected");
        ServerPlayer corner=survivor(world), outside=survivor(world);
        var block=new BlockPos(26,190,26);
        world.setBlockAndUpdate(block,Blocks.SNOW_BLOCK.defaultBlockState());
        corner.moveTo(30.5,191,30.5,0,0);
        outside.moveTo(31.5,191,26.5,0,0);
        world.addNewPlayer(corner);
        world.addNewPlayer(outside);
        try {
            var orb=ForgeRegistries.ENTITY_TYPES.getValue(id("frost_orb")).create(world);
            orb.moveTo(26.5,192,26.5,0,0);
            orb.setDeltaMovement(0,-2,0);
            world.addFreshEntity(orb);
            orb.tick();
            test.assertTrue(orb.isRemoved(),"Orb survived impact");
            test.assertTrue(corner.getHealth()<corner.getMaxHealth() && corner.hasEffect(ice) && corner.hasEffect(MobEffects.WEAKNESS),
                "Orb missed 4x4 offset or skipped debuffs");
            test.assertTrue(outside.getHealth()==outside.getMaxHealth() && !outside.hasEffect(ice),"Orb reached 5-block offset");
            test.assertTrue(world.getBlockState(block).is(Blocks.SNOW_BLOCK),"Orb damaged terrain");
            System.out.println("ICE_PROBE orb 9x9, corner struck, outside unharmed, terrain intact");
            test.succeed();
        } finally {
            world.removePlayerImmediately(corner,Entity.RemovalReason.DISCARDED);
            world.removePlayerImmediately(outside,Entity.RemovalReason.DISCARDED);
            world.setBlockAndUpdate(block,Blocks.AIR.defaultBlockState());
        }
        });
    }
    private static ServerPlayer survivor(ServerLevel level) {
        var profile=new GameProfile(UUID.randomUUID(),"IceGameTest");
        var player=new ServerPlayer(level.getServer(),level,profile);
        new ServerGamePacketListenerImpl(level.getServer(),new Connection(PacketFlow.SERVERBOUND),player);
        for (int tick=0;tick<61;tick++)player.tick();
        return player;
    }
    private static FakePlayer mock(ServerLevel level) {
        return new FakePlayer(level,new GameProfile(UUID.randomUUID(),"SnowfieldTest")) {
            @Override public boolean isInvulnerableTo(DamageSource source) { return false; }
            @Override public void displayClientMessage(net.minecraft.network.chat.Component msg,boolean overlay) {
                System.out.println("ICE_PROBE UI "+msg.getString());
            }
        };
    }
    private static ItemStack stack(String id) {
        return new ItemStack(Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(id(id))));
    }
    @GameTest(templateNamespace="ice_check")
    public static void passage(GameTestHelper test) {
        ServerLevel home = test.getLevel(), world = snow(test);
        BlockPos origin = test.absolutePos(new BlockPos(1,1,1));
        home.setBlockAndUpdate(origin.below(),Blocks.STONE.defaultBlockState());
        home.setBlockAndUpdate(origin,Blocks.AIR.defaultBlockState());
        home.setBlockAndUpdate(origin.above(),Blocks.AIR.defaultBlockState());
        FakePlayer player = mock(home);
        player.moveTo(origin,0,0);
        home.addNewPlayer(player);
        try {
            var compass = stack("snow_compass");
            player.setItemInHand(InteractionHand.MAIN_HAND,compass);
            test.assertTrue(compass.use(home,player,InteractionHand.MAIN_HAND).getResult().consumesAction(),"Entering Snowfield failed");
            test.assertTrue(player.level()==world && world.noCollision(player),"Snowfield arrival missing or blocked");
            test.assertTrue(!compass.isEmpty(),"Compass consumed on use");
            System.out.println("ICE_PROBE compass arrival "+player.blockPosition()+", returning to "+origin+" floor "+home.getBlockState(origin.below())+" tag "+player.getPersistentData());
            player.hasChangedDimension();
            player.getCooldowns().removeCooldown(compass.getItem());
            test.assertTrue(compass.use(world,player,InteractionHand.MAIN_HAND).getResult().consumesAction(),"Return travel failed");
            test.assertTrue(player.level()==home && player.blockPosition().equals(origin),"Home position lost "+player.blockPosition()+" vs "+origin);
            System.out.println("ICE_PROBE safe compass round trip");
            test.succeed();
        } finally {
            player.serverLevel().removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
        }
    }
    @GameTest(templateNamespace="ice_check",timeoutTicks=3300)
    public static void summons(GameTestHelper test) {
        ServerLevel world=snow(test);
        world.setChunkForced(0,0,true);
        test.runAfterDelay(44,()->{
            world.setChunkForced(0,0,false);
            checkPalace(test,0);
        });
    }

    private static final String[][] PALACES={
        {"troll_horn","frost_troll","tusk_keep","basalt_keeper","crag_ingot","troll_tusk"},
        {"royal_decree","ice_emperor","golden_court","gilt_halberdier","sunsteel_ingot","imperial_signet","millennial_ice_sword","crystal_bow"},
        {"divine_mirror","snow_goddess","sky_sanctum","seraph_guard","boreal_gem","heart_of_winter"}
    };

    private static void seal(ServerLevel world,ServerPlayer player,BlockPos pos) {
        player.moveTo(pos.getX()+.5,pos.getY()+.07,pos.getZ()+2.5,180,0);
        var hit=new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),net.minecraft.core.Direction.SOUTH,pos,false);
        world.getBlockState(pos).use(world,player,InteractionHand.MAIN_HAND,hit);
    }

    private static boolean storm(ServerLevel world){
        try{
            var c=Class.forName("io.github.n1ming.iceworld.world.WinterThrone");
            return (boolean)c.getMethod("storm").invoke(c.getMethod("get",ServerLevel.class).invoke(null,world));
        }catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
    }
    // Check actual placed block types. The terrain must survive both the old timeout and a second ritual.
    private static Map<BlockPos,net.minecraft.world.level.block.Block> debris(ServerLevel world,BlockPos spawn,int kind){
        var found=new HashMap<BlockPos,net.minecraft.world.level.block.Block>();
        int r=kind<0?33:22;
        for(BlockPos p:BlockPos.betweenClosed(spawn.offset(-r,0,-r),spawn.offset(r,2,r))){
            int dx=p.getX()-spawn.getX(),dz=p.getZ()-spawn.getZ();
            if(dx*dx+dz*dz>r*r)continue;
            var block=world.getBlockState(p).getBlock();
            boolean match=switch(kind){
                case 0 -> block==Blocks.MAGMA_BLOCK;
                case 1 -> block==Blocks.CHISELED_DEEPSLATE;
                case 2 -> block instanceof net.minecraft.world.level.block.SweetBerryBushBlock;
                case 3 -> block==Blocks.COBWEB;
                default -> block==Blocks.PACKED_ICE;
            };
            if(match)found.put(p.immutable(),block);
        }
        return found;
    }
    private static void checkDebris(GameTestHelper test,ServerLevel world,BlockPos spawn,String actor,
                                    Map<BlockPos,net.minecraft.world.level.block.Block> placed){
        test.assertTrue(!placed.isEmpty(),"No physical blocks left by "+actor);
        placed.forEach((p,block)->{
            test.assertTrue(world.getBlockState(p).is(block),"Disappeared after rematch "+actor+" "+p);
            int dx=p.getX()-spawn.getX(),dz=p.getZ()-spawn.getZ();
            test.assertTrue(dx*dx+dz*dz>=36 && !(Math.abs(dx)<=1 && dz>0),"Spawn path obstructed "+actor);
        });
        System.out.println("ICE_PROBE "+actor+" persistent debris after rematch: "+placed.size()+" "+new HashSet<>(placed.values()));
    }
    private static void checkPalace(GameTestHelper test,int number) {
        if (number==PALACES.length) {test.succeed();return;}
        ServerLevel world=snow(test);
        String[] row=PALACES[number];
        var player=survivor(world);
        player.setInvulnerable(true);
        player.moveTo(2.5,310,2.5,0,0);
        world.addNewPlayer(player);
        var call=stack(row[0]);
        player.setItemInHand(InteractionHand.MAIN_HAND,call);
        test.assertTrue(call.use(world,player,InteractionHand.MAIN_HAND).getResult().consumesAction()
                && !call.isEmpty(),"Travel failed "+row[2]);
        var struct=ResourceKey.create(Registries.STRUCTURE,id(row[2]));
        var start=world.structureManager().getStructureWithPieceAt(player.blockPosition(),struct);
        test.assertTrue(start.isValid(),"Missing structure at "+player.blockPosition()+" "+row[2]);
        var center=start.getChunkPos().getMiddleBlockPosition(start.getBoundingBox().minY()+64);
        var altar=center.offset(0,1,-24);
        var left=center.offset(-15,1,-31);
        var right=center.offset(15,1,-31);
        var spawn=center.offset(0,1,-53);
        int cx=center.getX()>>4,cz=center.getZ()>>4;
        System.out.println("ICE_PROBE "+row[2]+" center "+center+" arrived "+player.blockPosition());
        test.assertTrue(player.blockPosition().distSqr(spawn)>=145*145,"Not at gate");
        var forced=new HashSet<net.minecraft.world.level.ChunkPos>();
        int[][] newChests=new int[][][]{
                {{48,8,62},{54,8,78},{50,1,24},{49,15,24}},
                {{32,8,65},{60,8,74},{32,8,25},{61,8,27}},
                {{84,10,68},{96,10,74},{90,10,33},{81,10,38}}
        }[number];
        int[][] newGuards=new int[][][]{
                {{54,1,70},{39,8,65},{53,1,25},{47,15,24}},
                {{38,8,70},{55,8,70},{35,8,26},{55,8,32}},
                {{78,10,70},{96,10,68},{93,10,34},{79,10,32}}
        }[number];
        int[] secret=new int[][]{{50,1,28,47},{32,8,29,36,28},{90,10,37,86,93,95}}[number];
        for (int sign:new int[]{-1,1}) {
            for(var group:new int[][][]{newGuards,newChests}) for(int[] p:group)
                forced.add(new net.minecraft.world.level.ChunkPos(center.offset(sign*p[0],p[1],p[2])));
            for(int dx:new int[]{32,60}) for(int dz:new int[]{70,32}){
                BlockPos pos=center.offset(sign*dx,1,dz);
                var be=world.getBlockEntity(pos);
                test.assertTrue(be instanceof net.minecraft.world.level.block.entity.ChestBlockEntity,"Missing chest "+pos);
                var chest=(net.minecraft.world.level.block.entity.ChestBlockEntity)be;
                test.assertTrue(chest.countItem(stack(row[4]).getItem())>=3,"Missing chest loot "+row[4]);
                test.assertTrue(!world.getBlockState(pos.above()).isRedstoneConductor(world,pos.above()),"Blocked chest");
            }
            for(int[] g:new int[][]{{6,82},{6,49},{6,6},{20,70},{20,32},{45,32}})
                forced.add(new net.minecraft.world.level.ChunkPos(center.offset(sign*g[0],1,g[1])));
        }
        for(int i=-2;i<=2;i++)for(int k=-5;k<=0;k++)forced.add(new net.minecraft.world.level.ChunkPos(cx+i,cz+k));
        for(var c:List.copyOf(forced)) for(int ax=-1;ax<=1;ax++) for(int az=-1;az<=1;az++)
            forced.add(new net.minecraft.world.level.ChunkPos(c.x+ax,c.z+az));
        for(var c:forced){world.setChunkForced(c.x,c.z,true);world.getChunk(c.x,c.z);}
        for(var pos:number==1?List.of(altar,left,right):List.of(altar)){
            test.assertTrue(world.getBlockState(pos).is(ForgeRegistries.BLOCKS.getValue(id("oath_altar")))
                    && world.getBlockEntity(pos)!=null,"No altar at "+pos);
        }
        var box=new net.minecraft.world.phys.AABB(center).inflate(112);
        java.util.function.Supplier<List<Mob>> bosses=()->world.getEntitiesOfClass(Mob.class,box,
                e->e.getType()==ForgeRegistries.ENTITY_TYPES.getValue(id(row[1])) && !e.isRemoved());
        test.runAfterDelay(80,()->{
            var guards=world.getEntitiesOfClass(Mob.class,box,e->e.getType()==ForgeRegistries.ENTITY_TYPES.getValue(id(row[3])));
            System.out.println("ICE_PROBE "+row[2]+" auto bosses "+bosses.get().size()+" guards "+guards.size());
            test.assertTrue(bosses.get().isEmpty(),"Boss spawned before ritual");
            test.assertTrue(guards.size()>=20,"Missing sentries "+row[2]+" "+guards.size());
            var arrival=player.position();
            float yaw=player.getYRot(), pitch=player.getXRot();
            for (int sign:new int[]{-1,1}) {
                for(int[] p:newChests) {
                    var pos=center.offset(sign*p[0],p[1],p[2]);
                    test.assertTrue(world.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest
                                    && chest.countItem(stack(row[4]).getItem())>=3,
                            "Missing gallery chest or loot at "+pos);
                    test.assertTrue(!world.getBlockState(pos.above()).isRedstoneConductor(world,pos.above()),"Blocked gallery chest "+pos);
                }
                var door=center.offset(sign*secret[0],secret[1],secret[2]);
                java.util.function.IntConsumer press=i->{
                    var pos=center.offset(sign*secret[i],secret[1]+1,secret[2]);
                    player.moveTo(pos.getX()+.5,pos.getY()-.95,pos.getZ()+1.5,180,0);
                    var hit=new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),
                            net.minecraft.core.Direction.SOUTH,pos,false);
                    var event=new net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock(
                            player,InteractionHand.MAIN_HAND,pos,hit);
                    net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event);
                    test.assertTrue(event.isCanceled() && event.getCancellationResult().consumesAction(),"Inactive vault key "+pos);
                };
                test.assertTrue(!world.isEmptyBlock(door),"Already open vault at "+door);
                if (secret.length>4) {
                    press.accept(secret.length-1);
                    test.assertTrue(!world.isEmptyBlock(door),"Wrong order opened vault "+door);
                }
                for (int i=3;i<secret.length;i++) {
                    test.assertTrue(!world.isEmptyBlock(door),"Incomplete sequence opened vault "+door);
                    press.accept(i);
                }
                for (var cell:BlockPos.betweenClosed(door.west(),door.east().above(2)))
                    test.assertTrue(world.isEmptyBlock(cell),"Blocked vault opening "+cell);
            }
            player.moveTo(arrival.x,arrival.y,arrival.z,yaw,pitch);
            System.out.println("ICE_PROBE "+row[2]+" 16 loot chests, both vaults opened");
            player.getCooldowns().removeCooldown(call.getItem());
            call.use(world,player,InteractionHand.MAIN_HAND);
            test.assertTrue(bosses.get().isEmpty() && !call.isEmpty(),"Air-click bypass");
            var hand=InteractionHand.MAIN_HAND;
            Runnable prepare=()->{
                if(number==0){seal(world,player,altar);seal(world,player,altar);}
                if(number==1){
                    var relic=player.getMainHandItem();
                    player.setItemInHand(hand,new ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
                    seal(world,player,left);
                    player.setItemInHand(hand,relic);
                    seal(world,player,altar);
                    test.assertTrue(!relic.isEmpty(),"Incomplete trial accepted");
                    player.setItemInHand(hand,new ItemStack(net.minecraft.world.item.Items.BOW));
                    seal(world,player,right);
                    player.setItemInHand(hand,relic);
                }
                if(number==2) {
                    seal(world,player,altar);
                    var mirror=player.getMainHandItem();
                    player.setXRot(-90);
                    mirror.use(world,player,hand);
                    mirror.getItem().onUseTick(world,player,mirror,mirror.getUseDuration()-23);
                    player.setXRot(-25);
                    mirror.getItem().onUseTick(world,player,mirror,mirror.getUseDuration()-24);
                    test.assertTrue(!player.isUsingItem() && !mirror.isEmpty(),"Interrupted mirror ritual");
                }
            };
            Runnable summon=()->{
                if(number!=2){seal(world,player,altar);return;}
                player.moveTo(altar.getX()+.5,altar.getY()+.05,altar.getZ()+2,180,-90);
                player.setXRot(-90);
                var mirror=player.getMainHandItem();
                player.getCooldowns().removeCooldown(mirror.getItem());
                mirror.use(world,player,hand);
                for(int elapsed=0;elapsed<=40;elapsed++)
                    mirror.getItem().onUseTick(world,player,mirror,mirror.getUseDuration()-elapsed);
            };
            prepare.run();
            test.assertTrue(bosses.get().isEmpty() && !call.isEmpty(),"Incomplete ritual bypass");
            player.setItemInHand(hand,stack(PALACES[(number+1)%3][0]));
            seal(world,player,altar);
            test.assertTrue(bosses.get().isEmpty(),"Wrong offering bypass");
            player.setItemInHand(hand,call);
            var obstacle=spawn.above(number==2?19:2);
            var old=world.getBlockState(obstacle);
            world.setBlockAndUpdate(obstacle,Blocks.STONE.defaultBlockState());
            summon.run();
            test.assertTrue(bosses.get().isEmpty() && !call.isEmpty(),"Solid obstacle bypass");
            world.setBlockAndUpdate(obstacle,old);
            summon.run();
            test.assertTrue(bosses.get().size()==1 && call.isEmpty(),"Summon failed "+row[1]);
            Mob boss=bosses.get().get(0);
            test.assertTrue(boss.blockPosition().equals(spawn) && world.noCollision(boss),"Obstructed spawn");
            test.assertTrue(!boss.hurt(world.damageSources().generic(),1),"Unprotected arrival");
            var next=stack(row[0]);
            player.setItemInHand(InteractionHand.MAIN_HAND,next);
            prepare.run();summon.run();
            test.assertTrue(bosses.get().size()==1 && !next.isEmpty(),"Duplicate summon");
            var oldTerrain=number==0?debris(world,spawn,-1):null;
            if(number==0){
                boss.setNoAi(true);
                test.runAfterDelay(94,()->{
                    try{
                        boolean started=(boolean)boss.getClass().getMethod("invokeStrike",int.class,LivingEntity.class)
                                .invoke(boss,0,player);
                        test.assertTrue(started,"Troll could not trigger quake");
                    }catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
                });
            }
            if(number==2)test.runAfterDelay(192,()->{
                test.assertTrue(!storm(world),"Storm before awakening");
                boss.setNoAi(true);
                test.assertTrue(boss.hurt(world.damageSources().generic(),1200),"Cannot awaken storm");
            });
            test.runAfterDelay(number==2?420:number==0?151:109,()->{
                var cover=number==0?debris(world,spawn,-1):null;
                if(cover!=null)cover.keySet().removeAll(oldTerrain.keySet());
                if(number==2)test.assertTrue(storm(world) && boss.getMainHandItem().isEmpty(),"Missing storm or physical weapon");
                test.assertTrue(boss.hurt(world.damageSources().generic(),1),"Arrival did not complete");
                boss.hurt(world.damageSources().genericKill(),Float.MAX_VALUE);
                test.assertTrue(boss.isDeadOrDying(),"Boss survived");
                List<ItemEntity> drops=world.getEntitiesOfClass(ItemEntity.class,boss.getBoundingBox().inflate(5));
                for(int i=5;i<row.length;i++) {
                    var expected=stack(row[i]).getItem();
                    test.assertTrue(drops.stream().anyMatch(e->e.getItem().is(expected)),"Missing loot "+row[i]);
                }
                test.runAfterDelay(32,()->{
                    test.assertTrue(!boss.isRemoved() && boss.deathTime>20,"Missing death animation");
                    if(number==2)test.assertTrue(storm(world),"Storm stopped before finale");
                    prepare.run();summon.run();
                    test.assertTrue(bosses.get().size()==1 && !next.isEmpty(),"Duplicate during death");
                });
                test.runAfterDelay(number==2?452:105,()->{
                    test.assertTrue(boss.isRemoved(),"Death animation did not finish");
                    if(number==2){
                        test.assertTrue(!storm(world),"Storm lingered after finale");
                        System.out.println("ICE_PROBE Weather started on awakening, persisted through death, then released");
                    }
                    prepare.run();summon.run();
                    test.assertTrue(bosses.get().size()==1 && next.isEmpty(),"Rematch failed "+row[2]);
                    if(cover!=null)checkDebris(test,world,spawn,row[1],cover);
                    bosses.get().forEach(Entity::discard);
                    drops.forEach(Entity::discard);
                    System.out.println("ICE_PROBE "+row[1]+" 16 chests, ritual, clearance, arrival, death, drops and rematch OK");
                    world.removePlayerImmediately(player,Entity.RemovalReason.DISCARDED);
                    for(var c:forced)world.setChunkForced(c.x,c.z,false);
                    checkPalace(test,number+1);
                });
            });
        });
    }

    @GameTest(templateNamespace="ice_check")
    public static void landscapes(GameTestHelper test) {
        test.runAfterDelay(5,()->{
            ServerLevel world = snow(test);
            test.assertTrue(world.isRaining(),"Expected perpetual snowfall");
            test.assertTrue(!world.isThundering(),"Unexpected thunderstorm");
            test.assertTrue(!test.getLevel().isRaining(),"Weather leaked into overworld");
            int low = 321, high = -64, snowy = 0;
            Map<String,Integer> counts = new TreeMap<>();
            for(int cx=-2;cx<=2;cx++) for(int cz=-2;cz<=2;cz++) {
                var chunk = world.getChunk(cx,cz);
                for(int dx=0;dx<16;dx++) for(int dz=0;dz<16;dz++){
                    int x=cx*16+dx, z=cz*16+dz;
                    int y=world.getHeight(Heightmap.Types.WORLD_SURFACE,x,z)-1;
                    high=Math.max(y,high);
                    low=Math.min(y,low);
                    BlockPos p = new BlockPos(x,y,z);
                    if(world.getBlockState(p).is(Blocks.SNOW)) snowy++;
                    for(int k=0;k<=y;k++){
                        var state = chunk.getBlockState(new BlockPos(x,k,z));
                        var key = ForgeRegistries.BLOCKS.getKey(state.getBlock());
                        if(key!=null && key.getNamespace().equals("ice_world"))
                            counts.merge(key.getPath(),1,Integer::sum);
                    }
                }
            }
            System.out.println("ICE_PROBE landscape: range="+low+".."+high+" snowLayers="+snowy+"/6400 custom="+counts);
            test.assertTrue(high>low,"No elevation variation");
            test.assertTrue(snowy>0,"Snow layers missing");
            test.assertTrue(counts.containsKey("star_ice_ore"),"Star ice ore missing");
            test.succeed();
        });
    }
    @GameTest(templateNamespace="ice_check")
    public static void wildlife(GameTestHelper test) {
        ServerLevel world = snow(test);
        for(String name:List.of(
            "rime_stag","amber_marmot","lantern_owl","glacier_yak","shard_hound",
            "drift_wraith","snowshoe_hare","moon_fox","crown_penguin","snow_leopard",
            "winter_wolf","musk_ox","cloud_ram","dawn_bear","aurora_crane",
            "ice_seal","pine_marten","quartz_ibex","basalt_keeper","shale_maw",
            "fissure_beetle","slag_shaman","gilt_halberdier","vermilion_archer","mirror_blade",
            "clockwork_crab","seraph_guard","lunar_moth","aurora_jelly","prism_oracle","amber_bee","crystal_hummingbird","aurora_squirrel","plum_finch","candle_mole","snow_manta","lantern_toad","frost_alpaca","frost_mammoth","rime_boar","crystal_tortoise","ember_lynx","glacier_rhino","sentinel_elk","polar_walrus","snow_yeti","rift_wyvern","shard_spider","frost_reaper","hail_scorpion","blind_worm","polar_witch","crown_mimic","void_ray")){
            Mob animal=mob(test,world,name);
            test.assertTrue(world.addFreshEntity(animal),"Failed to spawn "+name);
            animal.tick();
            animal.discard();
        }
        System.out.println("ICE_PROBE 54 wild species spawned and ticked");
        test.succeed();
    }
    @GameTest(templateNamespace="ice_check")
    public static void rulers(GameTestHelper test) {
        test.runAfterDelay(30,()->{
        ServerLevel world = snow(test);
        Mob troll = mob(test,world,"frost_troll");
        test.assertTrue(troll.getBbHeight()==30 && troll.isMultipartEntity(),"Troll size or hitbox");
        troll.tick();
        Mob emperor=mob(test,world,"ice_emperor");
        LivingEntity target=EntityType.VILLAGER.create(world);
        target.moveTo(5.5,176,2.5,0,0);
        emperor.setTarget(target);
        emperor.tick();
        test.assertTrue(emperor.getMainHandItem().is(ForgeRegistries.ITEMS.getValue(id("millennial_ice_sword"))),"No sword in melee");
        test.assertTrue(target.hasEffect(ForgeRegistries.MOB_EFFECTS.getValue(id("frostbite"))),"No melee frostbite");
        target.moveTo(14.5,176,2.5,0,0);
        emperor.tick();
        test.assertTrue(emperor.getMainHandItem().is(ForgeRegistries.ITEMS.getValue(id("crystal_bow"))),"No bow at range");
        var arrows=world.getEntitiesOfClass(Arrow.class,emperor.getBoundingBox().inflate(4),a->a.getOwner()==emperor);
        test.assertTrue(!arrows.isEmpty(),"No instantaneous arrow, ticking="+world.isPositionEntityTicking(emperor.blockPosition())+", sight="+emperor.hasLineOfSight(target));
        arrows.forEach(Entity::discard);
        System.out.println("ICE_PROBE 30-block troll and immediate sword-to-bow switch");
        test.succeed();
        });
    }
    @GameTest(templateNamespace="ice_check")
    public static void armory(GameTestHelper test) {
        test.runAfterDelay(31,()->{
            ServerLevel world=snow(test);
            var player=survivor(world);
            player.moveTo(7.5,271,6.5,0,0);
            for (String set : List.of("crag","sunsteel","boreal")) {
                player.removeAllEffects();
                for (var piece : net.minecraft.world.item.ArmorItem.Type.values()) {
                    String key=set+"_"+piece.getName();
                    test.assertTrue(world.getRecipeManager().byKey(id(key)).isPresent(),"Missing recipe "+key);
                    player.setItemSlot(piece.getSlot(),stack(key));
                }
                player.tickCount=80;
                player.getInventory().tick();
                boolean active=switch(set) {
                    case "crag" -> player.hasEffect(MobEffects.DAMAGE_RESISTANCE);
                    case "sunsteel" -> player.hasEffect(MobEffects.DAMAGE_BOOST);
                    default -> player.hasEffect(MobEffects.MOVEMENT_SPEED) && player.hasEffect(MobEffects.SLOW_FALLING);
                };
                test.assertTrue(active,"Missing set bonus "+set);
                player.removeAllEffects();
                player.setItemSlot(EquipmentSlot.HEAD,ItemStack.EMPTY);
                player.getInventory().tick();
                test.assertTrue(player.getActiveEffects().isEmpty(),"Partial set bonus "+set);
            }
            for (String weapon : List.of("seismic_maul","rime_cleaver","dawn_saber","corona_staff","aurora_glaive","cloud_staff")) {
                test.assertTrue(world.getRecipeManager().byKey(id(weapon)).isPresent(),"Missing recipe "+weapon);
                var hand=InteractionHand.MAIN_HAND;
                var item=stack(weapon);
                player.setItemInHand(hand,item);
                var enemy=EntityType.ZOMBIE.create(world);
                enemy.moveTo(7.5,271,9.5,0,0);
                world.addFreshEntity(enemy);
                try {
                    if(weapon.equals("rime_cleaver")) item.hurtEnemy(enemy,player);
                    else {
                        test.assertTrue(item.use(world,player,hand).getResult().consumesAction(),"Skill failed "+weapon);
                        test.assertTrue(player.getCooldowns().isOnCooldown(item.getItem()),"No cooldown "+weapon);
                    }
                    boolean works=switch(weapon){
                        case "seismic_maul" -> enemy.getHealth()<enemy.getMaxHealth();
                        case "rime_cleaver" -> enemy.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
                        case "dawn_saber" -> player.getDeltaMovement().z>1;
                        case "corona_staff" -> enemy.hasEffect(MobEffects.GLOWING);
                        case "aurora_glaive" -> enemy.hasEffect(MobEffects.WEAKNESS) && enemy.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
                        default -> player.getDeltaMovement().y>1 && player.hasEffect(MobEffects.SLOW_FALLING);
                    };
                    test.assertTrue(works,"No skill effect "+weapon);
                } finally {enemy.discard();}
            }
            System.out.println("ICE_PROBE 12 armor pieces, set bonuses, 6 weapon skills, cooldowns and recipes OK");
            test.succeed();
        });
    }
    @GameTest(templateNamespace="ice_check")
    public static void ascension(GameTestHelper test) {
        ServerLevel world = snow(test);
        Mob boss=mob(test,world,"snow_goddess");
        Arrow arrow=new Arrow(world,boss);
        test.assertTrue(!boss.hurt(world.damageSources().arrow(arrow,boss),10),"Not immune to projectiles");
        test.assertTrue(boss.isNoGravity() && boss.getBbHeight()==1.95f,"Goddess height or gravity");
        test.assertTrue(boss.hurt(world.damageSources().generic(),900),"Missed phase transition");
        test.assertTrue(boss.getHealth()==boss.getMaxHealth()/2,"Phase skipped");
        for(int step=0; step<110; step++)boss.tick();
        test.assertTrue(boss.getBbHeight()==1.95f && boss.getBbWidth()==.65f,"Transition enlarged the queen");
        test.assertTrue(!boss.hurt(world.damageSources().generic(),10),"Not invulnerable during transition");
        float height = boss.getBbHeight();
        var snapshot = boss.saveWithoutId(new net.minecraft.nbt.CompoundTag());
        boss = mob(test,world,"snow_goddess");
        snapshot.putLong("PalaceCenter",boss.blockPosition().asLong());
        boss.load(snapshot);
        test.assertTrue(Math.abs(boss.getBbHeight()-height)<.01,"Reload lost transformation");
        test.assertTrue(!boss.hurt(world.damageSources().generic(),10),"Reload lost invulnerability");
        for(int step=0; step<111; step++)boss.tick();
        test.assertTrue(boss.getBbHeight()==1.95f && !boss.isMultipartEntity(),"Wrong final hitbox");
        var archer=survivor(world);
        archer.moveTo(boss.getX()+50,boss.getY(),boss.getZ(),0,0);
        test.assertTrue(!boss.hurt(world.damageSources().arrow(arrow,archer),10),"Shot from outside arena");
        archer.moveTo(boss.getX()+22,boss.getY()+16,boss.getZ(),0,0);
        test.assertTrue(!boss.hurt(world.damageSources().arrow(arrow,archer),10),"Shot from high tower");
        archer.moveTo(boss.getX()+28,boss.getY(),boss.getZ(),0,0);
        test.assertTrue(boss.hurt(world.damageSources().arrow(arrow,archer),10),"Arrow immunity persisted in divine form");
        System.out.println("ICE_PROBE projectile immunity, half health, invulnerable transformation across save/reload and 1.95-block final form");
        checkDivineSkills(test,world,boss,archer);
        test.succeed();
    }
    // Use the same probe against the remapped release and the development classes.
    private static void checkDivineSkills(GameTestHelper test,ServerLevel world,Mob q,ServerPlayer p){
        q.setNoAi(true);
        var home=q.position();
        p.moveTo(home.x,home.y,home.z+6,180,0);
        world.addNewPlayer(p);
        try {
            var invoke=q.getClass().getMethod("invokeSpell",int.class,net.minecraft.world.entity.LivingEntity.class);
            var shield=q.getClass().getMethod("shielded");
            var plan=q.getClass().getMethod("currentCast");
            test.assertTrue((int)q.getClass().getMethod("spellCount").invoke(q)==18,"Spell count");
            for(int k:new int[]{16,15,14,17}){
                p.setHealth(20);
                p.removeAllEffects();
                p.invulnerableTime=0;
                p.moveTo(home.x,home.y,home.z+6,180,0);
                if(k==16)q.setHealth(215);
                test.assertTrue((boolean)invoke.invoke(q,k,p),"Cannot start skill "+k);
                var cast=plan.invoke(q);
                var zones=(java.util.List<?>)cast.getClass().getMethod("zones").invoke(cast);
                int n=k==14?54:k==16?0:3;
                test.assertTrue(zones.size()==n,"Unexpected skill footprint "+k);
                int ticks=(int)cast.getClass().getMethod("duration").invoke(cast);
                int hits=0;
                double maxMove=0;
                for(int frame=0;frame<ticks;frame++){
                    if(k==16){
                        boolean live=frame<68;
                        test.assertTrue((boolean)shield.invoke(q)==live,"Shield timing "+frame);
                        if(live && frame%10==0){
                            var arrow=new Arrow(world,p);
                            test.assertTrue(!q.hurt(world.damageSources().magic(),13) &&
                                    !q.hurt(world.damageSources().playerAttack(p),13) &&
                                    !q.hurt(world.damageSources().arrow(arrow,p),13),"Barrier leaked");
                        }
                        var buff=q.getEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE);
                        test.assertTrue(buff!=null && buff.getAmplifier()==1,"Shield resistance "+frame);
                        if(frame<=68)test.assertTrue(q.getHealth()==215+6*(frame/10),"Aegis heal "+q.getHealth());
                        if(frame==68){
                            test.assertTrue((boolean)q.getClass().getMethod("eclipse").invoke(q),"Heal reset eclipse");
                            System.out.println("ICE_PROBE Aegis 215 to "+q.getHealth()+" and Resistance II, eclipse retained");
                            q.invulnerableTime=0;
                            test.assertTrue(q.hurt(world.damageSources().magic(),5),"Shield never released");
                        }
                    }
                    if(k==14 && frame>=39 && frame<=99 && (frame-39)%12==0){
                        Object z=zones.get((frame-39)/12*9);
                        var point=(net.minecraft.world.phys.Vec3)z.getClass().getMethod("from").invoke(z);
                        p.moveTo(point.x,point.y,point.z,0,0);
                    }
                    float hp=p.getHealth();
                    q.tick();
                    test.assertTrue(q.getBbHeight()==1.95f,"Skill enlarged queen");
                    maxMove=Math.max(maxMove,home.distanceTo(q.position()));
                    if(p.getHealth()<hp){
                        hits++;p.setHealth(20);
                        p.invulnerableTime=0;
                    }
                }
                test.assertTrue(plan.invoke(q)==null,"Skill did not end "+k);
                if(k==14)test.assertTrue(hits==6,"Expected one genuine hit per rain volley, got "+hits);
                if(k==15)test.assertTrue(hits==3,"Expected three separate mirror attacks, got "+hits);
                if(k==17)test.assertTrue(hits>=1 && maxMove>5,"Missing dash hit or movement");
                System.out.println("ICE_PROBE Divine "+k+" duration "+ticks+" zones "+n+" hits "+hits+" max displacement "+maxMove);
            }
            q.setHealth(205);
            q.tick();
            test.assertTrue((boolean)q.getClass().getMethod("eclipse").invoke(q) && q.getBbHeight()==1.95f,"Eclipse form");
        }catch(ReflectiveOperationException ex){
            throw new IllegalStateException("Snow goddess skill integration failed",ex);
        }finally{world.removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
    }
    @GameTest(templateNamespace="ice_check",template="armory")
    public static void relics(GameTestHelper test) {
        test.runAfterDelay(44,()->{
            ServerLevel world=snow(test);
            ServerPlayer player=survivor(world);
            player.moveTo(7.5,264,5.5,0,0);
            for (String set:List.of("ember","lunar")) {
                String reagent=set.equals("ember")?"ember_ingot":"lunar_prism";
                test.assertTrue(world.getRecipeManager().byKey(id(reagent)).isPresent(),"Missing recipe "+reagent);
                for(var type:net.minecraft.world.item.ArmorItem.Type.values()){
                    String key=set+"_"+type.getName();
                    test.assertTrue(world.getRecipeManager().byKey(id(key)).isPresent(),"Missing recipe "+key);
                    ItemStack armor=stack(key);
                    test.assertTrue(armor.getItem().isValidRepairItem(armor,stack(reagent)),"Wrong repair item "+key);
                    player.setItemSlot(type.getSlot(),armor);
                }
                player.tickCount=120;
                player.setHealth(6);
                player.getInventory().tick();
                test.assertTrue(set.equals("ember")
                    ? player.hasEffect(MobEffects.FIRE_RESISTANCE)&&player.hasEffect(MobEffects.DIG_SPEED)
                    : player.hasEffect(MobEffects.WATER_BREATHING)&&player.getHealth()==7,"Inactive set "+set);
                player.removeAllEffects();
                player.setItemSlot(EquipmentSlot.FEET,ItemStack.EMPTY);
                player.getInventory().tick();
                test.assertTrue(player.getActiveEffects().isEmpty(),"Incomplete set bonus "+set);
            }
            var hand=InteractionHand.MAIN_HAND;
            for(String name:List.of("millennial_ice_sword","rime_cleaver","ember_rapier","magma_axe","solar_disc",
                    "phoenix_rod","flare_lance","moon_scythe","graviton_mace","eclipse_dagger","winter_chime","arc_wand")){
                if(!name.equals("millennial_ice_sword"))
                    test.assertTrue(world.getRecipeManager().byKey(id(name)).isPresent(),"Missing recipe "+name);
                ItemStack weapon=stack(name);
                player.setItemInHand(hand,weapon);
                player.removeAllEffects();
                player.setHealth(8);
                if(name.equals("phoenix_rod"))player.setSecondsOnFire(4);
                var foe=EntityType.ZOMBIE.create(world);
                var second=EntityType.ZOMBIE.create(world);
                var cow=EntityType.COW.create(world);
                foe.moveTo(7.5,264,8.5,0,0);
                second.moveTo(7.5,264,10.5,0,0);
                cow.moveTo(8.8,264,7.5,0,0);
                for(var m:List.of(foe,second,cow))world.addFreshEntity(m);
                try{
                    test.assertTrue(player.gameMode.useItem(player,world,weapon,hand).consumesAction(),"Skill failed "+name);
                    test.assertTrue(player.getCooldowns().isOnCooldown(weapon.getItem()) && weapon.getDamageValue()>0,"Cost "+name);
                    test.assertTrue(!player.gameMode.useItem(player,world,weapon,hand).consumesAction(),"Cooldown bypass "+name);
                    test.assertTrue(cow.getHealth()==cow.getMaxHealth() && cow.getActiveEffects().isEmpty(),"Friendly fire "+name);
                    boolean ok=switch(name) {
                        case "millennial_ice_sword" -> foe.hasEffect(ForgeRegistries.MOB_EFFECTS.getValue(id("frostbite")));
                        case "rime_cleaver" -> foe.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
                        case "ember_rapier" -> foe.isOnFire() && second.isOnFire();
                        case "magma_axe" -> foe.getDeltaMovement().y>.5;
                        case "solar_disc" -> foe.hasEffect(MobEffects.WEAKNESS) && foe.hasEffect(MobEffects.GLOWING);
                        case "phoenix_rod" -> !player.isOnFire() && player.getHealth()==15 && player.hasEffect(MobEffects.FIRE_RESISTANCE);
                        case "flare_lance" -> foe.isOnFire() && second.isOnFire();
                        case "moon_scythe" -> player.getHealth()>8;
                        case "graviton_mace" -> foe.getDeltaMovement().z<0;
                        case "eclipse_dagger" -> player.hasEffect(MobEffects.INVISIBILITY) && player.hasEffect(MobEffects.MOVEMENT_SPEED);
                        case "winter_chime" -> foe.hasEffect(ForgeRegistries.MOB_EFFECTS.getValue(id("rooted")));
                        case "arc_wand" -> foe.getHealth()<foe.getMaxHealth() && second.getHealth()<second.getMaxHealth();
                        default -> false;
                    };
                    test.assertTrue(ok,"Missing active effect "+name);
                } finally {foe.discard();second.discard();cow.discard();}
            }
            System.out.println("ICE_PROBE Ember and Lunar armor, 12 weapon skills, cooldowns, durability and friendly-fire checks OK");
            test.succeed();
        });
    }

    // Exercise the packaged keys at real worldgen starts without linking against the mod.
    @GameTest(templateNamespace="ice_check",template="armory",timeoutTicks=2100)
    public static void labyrinths(GameTestHelper test) {
        test.runAfterDelay(54,()->checkLabyrinth(test,0));
    }

    private static final String[][] LABYRINTHS={
        {"cinder_bastion","cinder_scale","cinder_wyrm","cinder_fang"},
        {"bell_abbey","bell_clapper","bell_warden","toll_bell"},
        {"thorn_manor","thorn_bud","thorn_matron","rose_diadem"},
        {"prism_nest","prism_lens","prism_weaver","weaver_eye"}
    };

    private static void useMazeKey(ServerPlayer p,BlockPos pos,int south) {
        p.moveTo(pos.getX()+.5,pos.getY()+.08,pos.getZ()+south+.5,180,0);
        var hit=new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),
                net.minecraft.core.Direction.SOUTH,pos,false);
        p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(p,InteractionHand.MAIN_HAND,hit));
    }

    private static void checkLabyrinth(GameTestHelper test,int number) {
        if(number==LABYRINTHS.length){test.succeed();return;}
        String[] row=LABYRINTHS[number];
        ServerLevel world=snow(test);
        var p=survivor(world);
        p.moveTo(4.5,310,4.5,0,0);
        p.setInvulnerable(true);
        world.addNewPlayer(p);
        var hand=InteractionHand.MAIN_HAND;
        var key=stack(row[1]);
        p.setItemInHand(hand,key);
        test.assertTrue(key.use(world,p,hand).getResult().consumesAction() && !key.isEmpty(),"Travel failed "+row[0]);
        var structure=ResourceKey.create(Registries.STRUCTURE,id(row[0]));
        var start=world.structureManager().getStructureWithPieceAt(p.blockPosition(),structure);
        test.assertTrue(start.isValid(),"Wrong destination for "+row[1]+" at "+p.blockPosition());
        var center=start.getChunkPos().getMiddleBlockPosition(start.getBoundingBox().minY()+64);
        var altar=center.offset(0,11,-23);
        var spawn=center.offset(0,11,-52);
        test.assertTrue(p.blockPosition().distSqr(center.offset(0,1,96))<=16,"Key bypassed maze "+row[0]);
        var altarBlock=world.getBlockState(altar).getBlock();
        test.assertTrue(!world.isEmptyBlock(altar) && !world.isEmptyBlock(spawn.below()),"Missing arena "+row[0]);
        var forced=new HashSet<net.minecraft.world.level.ChunkPos>();
        var cp=new net.minecraft.world.level.ChunkPos(spawn);
        for(int x=-2;x<=2;x++)for(int z=-2;z<=3;z++){
            var c=new net.minecraft.world.level.ChunkPos(cp.x+x,cp.z+z);
            if(world.setChunkForced(c.x,c.z,true))forced.add(c);
            world.getChunk(c.x,c.z);
        }
        for(int s:new int[]{-1,1})for(int y:new int[]{1,11})for(int[] a:new int[][]{{24,20},{72,56},{48,68},{12,44}}) {
            var pos=center.offset(s*a[0],y,a[1]);
            test.assertTrue(world.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest
                    && !chest.isEmpty(),"Missing chest or loot in "+row[0]+" "+pos);
            test.assertTrue(!world.getBlockState(pos.above()).isRedstoneConductor(world,pos.above()),"Chest lid blocked "+pos);
        }
        var box=new net.minecraft.world.phys.AABB(spawn).inflate(40);
        java.util.function.Supplier<List<Mob>> bosses=()->world.getEntitiesOfClass(Mob.class,box,
                b->b.getType()==ForgeRegistries.ENTITY_TYPES.getValue(id(row[2])) && !b.isRemoved());
        Runnable setup=()->{
            if(number==0)p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(net.minecraft.world.item.Items.FLINT_AND_STEEL));
            if(number==1){useMazeKey(p,altar.west(8),2);useMazeKey(p,altar.east(8),2);}
            if(number==2)p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(net.minecraft.world.item.Items.POPPY));
        };
        Runnable summon=()->useMazeKey(p,altar,number==3?3:2);
        System.out.println("ICE_PROBE "+row[0]+" gate "+p.blockPosition()+" 16 chests");
        test.runAfterDelay(74,()->{
            test.assertTrue(bosses.get().isEmpty(),"Auto-summon in "+row[0]);
            p.getCooldowns().removeCooldown(key.getItem());
            key.use(world,p,hand);
            test.assertTrue(bosses.get().isEmpty() && !key.isEmpty(),"Air use bypassed "+row[1]);
            if(number==1)useMazeKey(p,altar.east(8),2);
            useMazeKey(p,altar,2);
            test.assertTrue(bosses.get().isEmpty() && !key.isEmpty(),"Missing requirement accepted "+row[1]);
            var wrong=stack(LABYRINTHS[(number+1)%4][1]);
            p.setItemInHand(hand,wrong);summon.run();
            test.assertTrue(bosses.get().isEmpty() && !wrong.isEmpty(),"Foreign key accepted "+row[1]);
            p.setItemInHand(hand,key);
            setup.run();
            var wall=spawn.above(19);
            var previous=world.getBlockState(wall);
            world.setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
            summon.run();
            test.assertTrue(bosses.get().isEmpty() && !key.isEmpty(),"Obstructed ritual accepted "+row[1]);
            world.setBlockAndUpdate(wall,previous);
            summon.run();
            test.assertTrue(bosses.get().size()==1 && key.isEmpty(),"Summon failed "+row[2]);
            if(number==0)test.assertTrue(p.getOffhandItem().getDamageValue()==1,"Igniter cost");
            if(number==2)test.assertTrue(p.getOffhandItem().isEmpty(),"Offering cost");
            var boss=bosses.get().get(0);
            float hp=new float[]{490,560,390,440}[number];
            test.assertTrue(boss.getHealth()==hp && boss.getMaxHealth()==hp && boss.blockPosition().equals(spawn)
                    && world.noCollision(boss),"Incorrect HP or position "+row[2]);
            test.assertTrue(!boss.hurt(world.damageSources().generic(),2),"Arrival vulnerable "+row[2]);
            var again=stack(row[1]);
            p.setItemInHand(hand,again);
            setup.run();summon.run();
            test.assertTrue(bosses.get().size()==1 && !again.isEmpty(),"Duplicate at arrival "+row[2]);
            p.moveTo(spawn.getX()+.5,spawn.getY()+.08,spawn.getZ()+10.5,180,0);
            p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            p.setInvulnerable(false);
            boss.setTarget(p);
            var oldTerrain=debris(world,spawn,number);
            int intro=new int[]{84,100,88,94}[number];
            test.runAfterDelay(intro+6,()->{
                test.assertTrue(boss.hurt(world.damageSources().generic(),5) && boss.getHealth()<hp,
                        "Shield did not expire "+row[2]);
            });
            test.runAfterDelay(intro+57,()->{
                var cover=debris(world,spawn,number);
                cover.keySet().removeAll(oldTerrain.keySet());
                test.assertTrue(p.getHealth()<p.getMaxHealth(),"First cast never hit player "+row[2]);
                p.setInvulnerable(true);p.clearFire();p.removeAllEffects();
                boss.hurt(world.damageSources().genericKill(),Float.MAX_VALUE);
                test.assertTrue(boss.isDeadOrDying(),"Boss survived defeat "+row[2]);
                var trophy=stack(row[3]).getItem();
                var relics=world.getEntitiesOfClass(ItemEntity.class,boss.getBoundingBox().inflate(5),e->e.getItem().is(trophy));
                test.assertTrue(relics.size()==1 && relics.get(0).hasPickUpDelay(),"Missing or premature loot "+row[3]);
                test.runAfterDelay(34,()->{
                    test.assertTrue(!boss.isRemoved() && boss.deathTime>20,"Short death "+row[2]);
                    setup.run();summon.run();
                    test.assertTrue(!again.isEmpty() && bosses.get().size()==1,"Duplicate during defeat "+row[2]);
                });
                test.runAfterDelay(113,()->{
                    test.assertTrue(boss.isRemoved() && world.getBlockState(altar).is(altarBlock),"Altar still locked "+row[2]);
                    p.setItemInHand(hand,new ItemStack(trophy));
                    test.assertTrue(p.gameMode.useItem(p,world,p.getMainHandItem(),hand).consumesAction()
                            && p.getCooldowns().isOnCooldown(trophy),"Inert reward "+row[3]);
                    p.setItemInHand(hand,again);setup.run();summon.run();
                    test.assertTrue(bosses.get().size()==1 && again.isEmpty(),"Rematch failed "+row[2]);
                    checkDebris(test,world,spawn,row[2],cover);
                    bosses.get().forEach(Entity::discard);relics.forEach(Entity::discard);
                    world.removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);
                    for(var c:forced)world.setChunkForced(c.x,c.z,false);
                    System.out.println("ICE_PROBE "+row[2]+" ritual, damage, death, "+row[3]+" skill and rematch OK");
                    checkLabyrinth(test,number+1);
                });
            });
        });
    }

    private static ItemStack craft(ServerLevel level, FakePlayer player, String... cells) {
        var grid = new net.minecraft.world.inventory.TransientCraftingContainer(player.inventoryMenu,3,3);
        for (int i = 0; i < cells.length; i++) {
            if (cells[i].isEmpty()) continue;
            var key = cells[i].contains(":") ? ResourceLocation.parse(cells[i]) : id(cells[i]);
            var item = ForgeRegistries.ITEMS.getValue(key);
            if (item == null || item == net.minecraft.world.item.Items.AIR)
                throw new AssertionError("Unknown ingredient " + key);
            grid.setItem(i, new ItemStack(item));
        }
        var type = net.minecraft.world.item.crafting.RecipeType.CRAFTING;
        return level.getRecipeManager().getRecipeFor(type, grid, level)
                .orElseThrow(() -> new AssertionError("No recipe for " + Arrays.toString(cells)))
                .assemble(grid, level.registryAccess());
    }

    @GameTest(templateNamespace="ice_check",template="armory")
    public static void workbench(GameTestHelper test) {
        ServerLevel level = test.getLevel();
        var player = mock(level);
        String stick="minecraft:stick";
        for (String material : List.of("crag_ingot","sunsteel_ingot","boreal_gem","ember_ingot","lunar_prism")) {
            String name = material.substring(0, material.indexOf('_'));
            var results = List.of(
                craft(level, player, "",material,"","",material,"","",stick),
                craft(level, player, material,material,material,"",stick,"","",stick),
                craft(level, player, "",material,material,"",stick,material,"",stick),
                craft(level, player, material,"","",stick,"","",stick),
                craft(level, player, material,material,"","",stick,"","",stick)
            );
            int i=0;
            for (String kind : List.of("sword","pickaxe","axe","shovel","hoe")) {
                var tool=results.get(i++);
                var key=name+"_"+kind;
                test.assertTrue(tool.is(stack(key).getItem()), "Wrong crafting result for "+key);
                test.assertTrue(tool.getItem().isValidRepairItem(tool,stack(material)) && tool.isDamageableItem(),
                        "Missing repair material or durability for "+key);
            }
            var pickaxe=results.get(1);
            test.assertTrue(pickaxe.isCorrectToolForDrops(Blocks.DIAMOND_ORE.defaultBlockState()),"Can't mine diamond "+name);
            test.assertTrue(pickaxe.isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState()) ==
                    !(name.equals("crag") || name.equals("sunsteel")), "Wrong obsidian tier "+name);
        }
        String stone="froststone";
        test.assertTrue(craft(level,player,stone,stone,stone,"",stick,"","",stick).is(net.minecraft.world.item.Items.STONE_PICKAXE),
                "Vanilla stone tools");
        test.assertTrue(craft(level,player,stone,stone,stone,stone,"",stone,stone,stone,stone).is(Blocks.FURNACE.asItem()),"Vanilla furnace");
        var rods = craft(level,player, "star_ice","","","imperial_signet","","","star_ice");
        String rod="royal_crystal_rod", string="minecraft:string";
        test.assertTrue(rods.is(stack(rod).getItem()) && rods.getCount()==4, "Crystal grip recipe");
        var bow = craft(level,player, "",rod,string,rod,"",string,"",rod,string);
        var mirror = craft(level,player, string,rod,"",string,"",rod,string,rod);
        var sword = craft(level,player, "boreal_gem","","","boreal_gem","","",rod);
        test.assertTrue(bow.is(stack("crystal_bow").getItem()) && mirror.is(bow.getItem()) &&
                sword.is(stack("millennial_ice_sword").getItem()), "Ice arms, including mirrored bow");
        for(var weapon : List.of(bow,sword)) {
            test.assertTrue(weapon.getItem().isValidRepairItem(weapon,stack("star_ice")), "Star ice repair");
        }
        System.out.println("ICE_PROBE 25 crafted tools, tiers, repairs, royal grips, sword and mirrored bow OK");
        test.succeed();
    }

    @GameTest(templateNamespace="ice_check",template="armory")
    public static void quarry(GameTestHelper test) {
        var level=snow(test);
        var player=mock(level);
        String[] types={"crag","sunsteel","boreal","ember","lunar","star_ice"};
        String[] materials={"raw_crag","raw_sunsteel","boreal_gem","raw_ember","lunar_prism","star_ice"};
        var at=new BlockPos(0,100,0);
        for(int i=0; i<types.length; i++) {
            for(String prefix:List.of("","deepslate_")) {
                String name=prefix+types[i]+"_ore";
                var state=ForgeRegistries.BLOCKS.getValue(id(name)).defaultBlockState();
                var tool=stack("boreal_pickaxe");
                test.assertTrue(tool.isCorrectToolForDrops(state),"Boreal pickaxe cannot mine "+name);
                test.assertTrue(stack("crag_pickaxe").isCorrectToolForDrops(state)==(i!=3 && i!=4),"Iron tier "+name);
                var loot=net.minecraft.world.level.block.Block.getDrops(state,level,at,null,player,tool);
                test.assertTrue(!loot.isEmpty() && loot.get(0).is(stack(materials[i]).getItem()),"Wrong drop "+name+" "+loot);
                tool.enchant(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH,1);
                var silk=net.minecraft.world.level.block.Block.getDrops(state,level,at,null,player,tool);
                test.assertTrue(silk.size()==1 && silk.get(0).is(stack(name).getItem()), "Silk touch "+name);
            }
            String mat=materials[i];
            if (mat.startsWith("raw_")) {
                var input=new net.minecraft.world.SimpleContainer(stack(mat));
                var furnace=net.minecraft.world.item.crafting.RecipeType.SMELTING;
                var blast=net.minecraft.world.item.crafting.RecipeType.BLASTING;
                var recipes=level.getRecipeManager();
                var ingot=stack(types[i]+"_ingot").getItem();
                test.assertTrue(recipes.getRecipeFor(furnace,input,level).orElseThrow().assemble(input,level.registryAccess()).is(ingot),"Smelting "+mat);
                test.assertTrue(recipes.getRecipeFor(blast,input,level).orElseThrow().assemble(input,level.registryAccess()).is(ingot),"Blasting "+mat);
            }
            String[] nine=new String[9];
            Arrays.fill(nine,mat);
            String cube=mat.startsWith("raw_")?mat+"_block":types[i]+"_block";
            test.assertTrue(craft(level,player,nine).is(stack(cube).getItem()),"Compression "+mat);
            var back=craft(level,player,cube);
            test.assertTrue(back.is(stack(mat).getItem()) && back.getCount()==9,"Unpacking "+mat);
        }
        System.out.println("ICE_PROBE 12 ore drops and silk touch, 6 storage cycles and dual furnaces OK");
        test.succeed();
    }

    @GameTest(templateNamespace="ice_check",template="armory")
    public static void harvest(GameTestHelper test) {
        var level=test.getLevel();
        var player=mock(level);
        var pos=test.absolutePos(new BlockPos(1,2,1));
        var backup=level.getBlockState(pos);
        var below=level.getBlockState(pos.below());
        try {
            for(String key:List.of("rime_log","rime_wood")) {
                var state=ForgeRegistries.BLOCKS.getValue(id(key)).defaultBlockState()
                        .setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS,net.minecraft.core.Direction.Axis.X);
                level.setBlockAndUpdate(pos,state);
                player.setItemInHand(InteractionHand.MAIN_HAND,stack("crag_axe"));
                var hit=new net.minecraft.world.phys.BlockHitResult(pos.getCenter(),net.minecraft.core.Direction.UP,pos,false);
                var context=new net.minecraft.world.item.context.UseOnContext(player,InteractionHand.MAIN_HAND,hit);
                player.getMainHandItem().useOn(context);
                var stripped=level.getBlockState(pos);
                test.assertTrue(stripped.is(ForgeRegistries.BLOCKS.getValue(id("stripped_"+key)))
                        && stripped.getValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS)==net.minecraft.core.Direction.Axis.X,"Axe strip "+key);
                for(String k : List.of(key, "stripped_"+key)) {
                    var boards=craft(level,player,k);
                    test.assertTrue(boards.is(stack("rime_planks").getItem()) && boards.getCount()==4,"Planks "+k);
                }
            }
            String plank="rime_planks";
            var sticks=craft(level,player,plank,"","",plank);
            test.assertTrue(sticks.is(net.minecraft.world.item.Items.STICK) && sticks.getCount()==4,"Vanilla sticks");
            test.assertTrue(craft(level,player,plank,plank,"",plank,plank).is(net.minecraft.world.item.Items.CRAFTING_TABLE),"Plank tag");
            level.setBlockAndUpdate(pos.below(),Blocks.DIRT.defaultBlockState());
            for (String[] pair:new String[][]{{"rime_seeds","rime_sapling"},{"aurora_seeds","aurora_bloom"},{"hoarfrost_seeds","hoarfrost_fern"},{"frostroot_seeds","frostroot_seeds"}}) {
                var sprout=ForgeRegistries.BLOCKS.getValue(id(pair[0]));
                level.setBlockAndUpdate(pos,sprout.defaultBlockState());
                for(int i=0; i<3 && level.getBlockState(pos).is(sprout); i++)
                    net.minecraft.world.item.BoneMealItem.growCrop(new ItemStack(net.minecraft.world.item.Items.BONE_MEAL),level,pos);
                var grown=level.getBlockState(pos);
                test.assertTrue(grown.is(ForgeRegistries.BLOCKS.getValue(id(pair[1]))), "Seed growth "+pair[0]);
                if(pair[0].equals(pair[1]))test.assertTrue(grown.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AGE_2)==2,"Root maturity");
            }
        } finally {
            level.setBlockAndUpdate(pos,backup);
            level.setBlockAndUpdate(pos.below(),below);
        }
        System.out.println("ICE_PROBE Axe stripping, 4 log conversions, vanilla wooden recipes and 4 seed cycles OK");
        test.succeed();
    }

    @GameTest(templateNamespace="ice_check",template="armory",timeoutTicks=250)
    public static void kitchen(GameTestHelper test) {
        var level=test.getLevel();
        var player=mock(level);
        var meat=stack("frozen_venison");
        meat.finishUsingItem(level,player);
        for(var effect:List.of(MobEffects.MOVEMENT_SLOWDOWN,MobEffects.WEAKNESS))
            test.assertTrue(player.hasEffect(effect) && player.getEffect(effect).getDuration()==1200,"Frozen food duration");
        var sword=stack("boreal_sword");
        sword.enchant(net.minecraft.world.item.enchantment.Enchantments.FIRE_ASPECT,1);
        player.setItemInHand(InteractionHand.MAIN_HAND,stack("frozen_venison"));
        player.setItemInHand(InteractionHand.OFF_HAND,sword);
        player.setShiftKeyDown(true);
        var result=player.getMainHandItem().use(level,player,InteractionHand.MAIN_HAND);
        test.assertTrue(result.getObject().is(stack("raw_venison").getItem()) && sword.getDamageValue()==1,"Fire-aspect thaw");
        var pos=test.absolutePos(new BlockPos(1,1,1));
        player.setItemInHand(InteractionHand.MAIN_HAND,sword);
        player.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
        var hunting=snow(test);
        hunting.getChunk(5,5);
        var hunter=mock(hunting);
        hunter.setItemInHand(InteractionHand.MAIN_HAND,sword);
        for (boolean hot: List.of(false,true)) {
            var deer=mob(test,hunting,"rime_stag");
            deer.moveTo(94.5,185,94.5,0,0);
            hunting.addFreshEntity(deer);
            var source=hot?hunting.damageSources().playerAttack(hunter):hunting.damageSources().generic();
            // The Snowfield is a secondary dimension. Newly loaded entity sections may
            // not be queryable yet, so inspect the actual final Forge drop event.
            var drops=new ArrayList<ItemEntity>();
            java.util.function.Consumer<net.minecraftforge.event.entity.living.LivingDropsEvent> listener=event->{
                if (event.getEntity()==deer) drops.addAll(event.getDrops());
            };
            var bus=net.minecraftforge.common.MinecraftForge.EVENT_BUS;
            bus.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST,false,
                    net.minecraftforge.event.entity.living.LivingDropsEvent.class,listener);
            try {
                deer.hurt(source,1000);
            } finally {
                bus.unregister(listener);
            }
            var expected=stack(hot?"raw_venison":"frozen_venison").getItem();
            test.assertTrue(drops.stream().anyMatch(e->e.getItem().is(expected))
                    && drops.stream().noneMatch(e->e.getItem().is(net.minecraft.world.item.Items.MUTTON)),
                    "Expected "+expected+" from deer, got "+drops);
            drops.forEach(ItemEntity::discard);
            deer.discard();
        }
        var recipe=net.minecraft.world.item.crafting.RecipeType.SMELTING;
        var container=new net.minecraft.world.SimpleContainer(stack("frozen_venison"));
        test.assertTrue(level.getRecipeManager().getRecipeFor(recipe,container,level).isEmpty(),"Frozen food bypassed thawing");
        var backup=level.getBlockState(pos);
        level.setBlockAndUpdate(pos,ForgeRegistries.BLOCKS.getValue(id("thawing_furnace")).defaultBlockState());
        var oven=(net.minecraft.world.Container)level.getBlockEntity(pos);
        test.assertTrue(oven!=null && oven.canPlaceItem(0,stack("frozen_venison")) && !oven.canPlaceItem(0,stack("raw_venison")),"Thawing oven slots");
        oven.setItem(0,stack("frozen_venison"));
        oven.setItem(1,new ItemStack(net.minecraft.world.item.Items.COAL));
        test.runAfterDelay(35,()->{
            var entity=level.getBlockEntity(pos);
            var saved=entity.saveWithFullMetadata();
            test.assertTrue(saved.getInt("FuelDuration") > 0 && saved.getShort("CookTime") > 0, "Missing stored fuel or progress");
            entity.load(saved);
        });
        test.runAfterDelay(100,()->{
            try {
                test.assertTrue(oven.getItem(2).is(stack("raw_venison").getItem()), "Thawing furnace output "+oven.getItem(2));
                container.setItem(0,oven.getItem(2).copy());
                var cooked=level.getRecipeManager().getRecipeFor(recipe,container,level).orElseThrow().assemble(container,level.registryAccess());
                test.assertTrue(cooked.is(stack("cooked_venison").getItem()),"Cooked venison");
                var stew=craft(level,player,"minecraft:bowl","cooked_venison","frostroot");
                test.assertTrue(stew.is(stack("frostroot_stew").getItem()), "Frostroot stew");
                var bowl=stew.finishUsingItem(level,player);
                test.assertTrue(bowl.is(net.minecraft.world.item.Items.BOWL), "Return bowl");
                System.out.println("ICE_PROBE Cold and fire kills, 1200 tick penalties, Fire Aspect, fueled thawing and cooking OK");
            } finally {
                oven.clearContent();
                level.setBlockAndUpdate(pos,backup);
            }
            test.succeed();
        });
    }
}
