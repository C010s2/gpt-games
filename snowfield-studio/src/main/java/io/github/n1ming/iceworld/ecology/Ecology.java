package io.github.n1ming.iceworld.ecology;
import java.util.function.Supplier;

import io.github.n1ming.iceworld.world.Palace;
import net.minecraft.core.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

import java.util.*;
import static net.minecraft.world.item.Items.*;

public final class Ecology {
    static final String MOD="ice_world";
    private static final DeferredRegister<EntityType<?>> ENTITIES=DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE,MOD);
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ITEM,MOD);
    static final Map<Species,Supplier<EntityType<? extends PathfinderMob>>> TYPES=new EnumMap<>(Species.class);
    public static final List<Supplier<Item>> EGGS;
    enum Species {
        AMBER_BEE(.52,.49,8,.25,0,0,POPPY,0xffb038,0x3a2932,true),
        CRYSTAL_HUMMINGBIRD(.42,.46,7,.31,0,0,SUGAR,0x29bab5,0xe7adff,true),
        AURORA_SQUIRREL(.46,.62,10,.34,0,0,PUMPKIN_SEEDS,0x9f6364,0x5fead6,false),
        PLUM_FINCH(.42,.54,8,.26,0,0,MELON_SEEDS,0xdb588e,0x692840,true),
        CANDLE_MOLE(.58,.51,14,.2,0,2,BROWN_MUSHROOM,0x644961,0xffc564,false),
        SNOW_MANTA(1.05,.68,20,.22,0,1,TROPICAL_FISH,0xb9e9ff,0x5986cd,true),
        LANTERN_TOAD(.68,.56,12,.24,0,0,SLIME_BALL,0x309d72,0xfbdf68,false),
        FROST_ALPACA(.9,1.79,27,.23,0,2,HAY_BLOCK,0xede7de,0xb05343,false),
        FROST_MAMMOTH(2.12,2.68,82,.19,11,6,CARROT,0x674338,0xc2e8ff,false),
        RIME_BOAR(1.16,1.09,28,.29,6,2,POTATO,0x997458,0x4cbbcf,false),
        CRYSTAL_TORTOISE(1.42,.98,39,.16,4,12,SEAGRASS,0x377477,0xa8a8ff,false),
        EMBER_LYNX(.97,1.02,25,.34,6,1,CHICKEN,0xcb6138,0x572340,false),
        GLACIER_RHINO(1.88,1.96,68,.245,9,9,WHEAT,0x6680a1,0xd3fafa,false),
        SENTINEL_ELK(1.21,2.08,42,.3,7,3,APPLE,0x216963,0xffde81,false),
        POLAR_WALRUS(1.38,1.16,44,.22,7,4,COD,0x916b5f,0xe9d1a7,false),
        SNOW_YETI(1.69,2.86,62,.27,9,4,RABBIT,0xc8dbf2,0x314864,false),
        RIFT_WYVERN(1.48,1.52,42,.29,6,4,null,0x523f96,0x6df5ff,true),
        SHARD_SPIDER(1.23,.8,22,.32,4,2,null,0x242a42,0x39dccb,false),
        FROST_REAPER(.85,2.26,34,.27,7,5,null,0x24345b,0x95fcff,false),
        HAIL_SCORPION(1.15,.89,29,.27,5,6,null,0x4b447f,0xf6bb5b,false),
        BLIND_WORM(.84,1.58,28,.23,6,2,null,0x68406a,0xf494bd,false),
        POLAR_WITCH(.72,2.23,28,.24,5,1,null,0x312654,0xe296ff,false),
        CROWN_MIMIC(1.02,1.12,37,.24,7,8,null,0x763832,0xffc24e,false),
        VOID_RAY(1.21,.78,25,.3,5,2,null,0x202744,0x967cff,true);
        final String id=name().toLowerCase(Locale.ROOT);
        final float w,h;
        final int hp,damage,armor,base,accent;
        final double speed;
        final Item food;
        final boolean flies;
        Species(double w,double h,int hp,double speed,int damage,int armor,Item food,int base,int accent,boolean flies){
            this.w=(float)w;this.h=(float)h;this.hp=hp;this.speed=speed;this.damage=damage;this.armor=armor;
            this.food=food;this.base=base;this.accent=accent;this.flies=flies;
        }
        boolean hostile(){return food==null;}
    }
    static {
        List<Supplier<Item>> eggs=new ArrayList<>();
        for(Species k:Species.values()){
            Supplier<EntityType<? extends PathfinderMob>> type=ENTITIES.register(k.id,()->{
                if(k.hostile()) return EntityType.Builder.<Nightmare>of((t,l)->new Nightmare(t,l,k),MobCategory.MONSTER)
                    .sized(k.w,k.h).clientTrackingRange(9).build(MOD+":"+k.id);
                return EntityType.Builder.<Alpine>of((t,l)->new Alpine(t,l,k),MobCategory.CREATURE)
                    .sized(k.w,k.h).clientTrackingRange(9).build(MOD+":"+k.id);
            });
            TYPES.put(k,type);
            eggs.add(ITEMS.register(k.id+"_spawn_egg",()->new DeferredSpawnEggItem(type,k.base,k.accent,new Item.Properties())));
        }
        EGGS=List.copyOf(eggs);
    }
    private Ecology(){}
    public static void register(IEventBus bus){
        ENTITIES.register(bus); ITEMS.register(bus);
        bus.addListener(Ecology::attributes);
        bus.addListener(Ecology::placements);
    }
    private static void attributes(EntityAttributeCreationEvent e){
        TYPES.forEach((k,t)->{
            var a=(k.hostile()? Monster.createMonsterAttributes():Mob.createMobAttributes())
                .add(Attributes.MAX_HEALTH,k.hp).add(Attributes.ARMOR,k.armor)
                .add(Attributes.MOVEMENT_SPEED,k.speed).add(Attributes.FOLLOW_RANGE,k.hostile()?24:14);
            if(k.damage>0) a.add(Attributes.ATTACK_DAMAGE,k.damage);
            if(k.flies)a.add(Attributes.FLYING_SPEED,k.speed*1.25);
            if(k.w>=1.5) a.add(Attributes.KNOCKBACK_RESISTANCE,.64);
            e.put(t.get(),a.build());
        });
    }
    private static void placements(RegisterSpawnPlacementsEvent e){
        TYPES.forEach((k,t)->e.register(t.get(),net.minecraft.world.entity.SpawnPlacementTypes.NO_RESTRICTIONS,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,level,why,pos,random)->{
                if((why==MobSpawnType.NATURAL || why==MobSpawnType.CHUNK_GENERATION)
                        && level.getChunk(pos).getAllReferences().keySet().stream().anyMatch(Palace.class::isInstance)) return false;
                var below=pos.below();
                var state=level.getBlockState(below);
                if(!level.getFluidState(pos).isEmpty() || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)
                    || !(state.is(BlockTags.SNOW)||state.isFaceSturdy(level,below,Direction.UP)))return false;
                return k.hostile()? level.getDifficulty()!=Difficulty.PEACEFUL&&Monster.isDarkEnoughToSpawn(level,pos,random)
                                  : level.getRawBrightness(pos,0)>=8;
            },RegisterSpawnPlacementsEvent.Operation.REPLACE));
    }
}
