package io.github.n1ming.iceworld.boss;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class Bosses {
    private static final DeferredRegister<EntityType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "ice_world");
    private static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "ice_world");

    public static final RegistryObject<EntityType<FrostTroll>> TROLL = TYPES.register("frost_troll",
            () -> EntityType.Builder.of(FrostTroll::new, MobCategory.MONSTER)
                    .sized(9, 30).clientTrackingRange(12).updateInterval(2).build("ice_world:frost_troll"));
    public static final RegistryObject<EntityType<IceEmperor>> EMPEROR = TYPES.register("ice_emperor",
            () -> EntityType.Builder.of(IceEmperor::new, MobCategory.MONSTER)
                    .sized(0.85f, 2.3f).clientTrackingRange(10).updateInterval(2).build("ice_world:ice_emperor"));
    public static final RegistryObject<EntityType<SnowGoddess>> GODDESS = TYPES.register("snow_goddess",
            () -> EntityType.Builder.of(SnowGoddess::new, MobCategory.MONSTER)
                    .sized(.65f, 1.95f).clientTrackingRange(14).updateInterval(1).build("ice_world:snow_goddess"));
    public static final RegistryObject<EntityType<FrostOrb>> ORB = TYPES.register("frost_orb",
            () -> EntityType.Builder.<FrostOrb>of(FrostOrb::new, MobCategory.MISC)
                    .sized(0.55f, 0.55f).clientTrackingRange(8).updateInterval(2).build("ice_world:frost_orb"));
    public static final RegistryObject<MobEffect> ROOTED = EFFECTS.register("rooted", Rooted::new);
    public static final RegistryObject<MobEffect> FROSTBITE = EFFECTS.register("frostbite", Frostbite::new);

    private Bosses() {}

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        EFFECTS.register(bus);
        bus.addListener(Bosses::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(TROLL.get(), IceBoss.attributes(420, 0.24, 10, 1).build());
        event.put(EMPEROR.get(), IceBoss.attributes(270, 0.34, 12, 0.55).build());
        event.put(GODDESS.get(), IceBoss.attributes(920, 0.29, 8, 1).build());
    }
}
