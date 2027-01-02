package io.github.n1ming.iceworld.wardens;
import java.util.function.Supplier;

import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;
import java.util.List;
import java.util.stream.IntStream;

public final class Wardens {
    static final String[] IDS={"cinder_wyrm","bell_warden","thorn_matron","prism_weaver"};
    static final int[] HP={490,560,390,440}, IN={84,100,88,94}, OUT={92,104,90,98};
    static final float[] WIDTH={5,3.8f,1.45f,5.4f}, HEIGHT={7,10,4,6};
    static final int[] TINT={0xff7230,0xffcf68,0xff3e96,0x9b7aff};
    static final int[] LIGHT={0xffd65a,0x3be0cc,0x90ef79,0x59e8ff};
    private static final DeferredRegister<EntityType<?>> ENTITIES=DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE,IceWorld.ID);
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ITEM,IceWorld.ID);
    private static final String[] LOOT={"cinder_fang","toll_bell","rose_diadem","weaver_eye"};
    public static final List<Supplier<EntityType<Sentinel>>> TYPES=IntStream.range(0,4).<Supplier<EntityType<Sentinel>>>mapToObj(i->
            ENTITIES.register(IDS[i],()->EntityType.Builder.<Sentinel>of((type,level)->new Sentinel(type,level,i),MobCategory.MONSTER)
                    .sized(WIDTH[i],HEIGHT[i]).clientTrackingRange(10).updateInterval(2).build("ice_world:"+IDS[i]))).toList();
    public static final List<Supplier<Item>> REWARDS=IntStream.range(0,4).<Supplier<Item>>mapToObj(i->
            ITEMS.<Item>register(LOOT[i],()->new Trophy(i))).toList();

    public static void register(IEventBus bus){
        ENTITIES.register(bus);ITEMS.register(bus);
        bus.addListener(Wardens::attributes);
    }
    private static void attributes(EntityAttributeCreationEvent event) {
        for(int i=0;i<4;i++)event.put(TYPES.get(i).get(),Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH,HP[i]).add(Attributes.ARMOR,new int[]{9,14,6,8}[i])
                .add(Attributes.FOLLOW_RANGE,45).add(Attributes.MOVEMENT_SPEED,.23)
                .add(Attributes.ATTACK_DAMAGE,8).add(Attributes.KNOCKBACK_RESISTANCE,.93).build());
    }
    private Wardens(){}
}
