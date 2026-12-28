package io.github.n1ming.iceworld.fauna;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.*;

public final class Fauna {
    static final String MOD = "ice_world";
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD);

    enum Kind {
        SNOWSHOE_HARE(SnowAnimal.Hare::new, .47f, .63f, 8, .31, 0, 0, Items.CARROT, 0xedf5fa, 0x806c91,
                SoundEvents.RABBIT_AMBIENT, SoundEvents.RABBIT_HURT, SoundEvents.RABBIT_DEATH),
        MOON_FOX(SnowAnimal.Fox::new, .66f, .83f, 14, .32, 0, 0, Items.SWEET_BERRIES, 0x7683b8, 0xffe8c0,
                SoundEvents.FOX_AMBIENT, SoundEvents.FOX_HURT, SoundEvents.FOX_DEATH),
        CROWN_PENGUIN(SnowAnimal.Penguin::new, .65f, 1.02f, 14, .21, 0, 0, Items.COD, 0x27354d, 0xffb840,
                SoundEvents.DOLPHIN_AMBIENT, SoundEvents.PARROT_HURT, SoundEvents.PARROT_DEATH),
        SNOW_LEOPARD(SnowAnimal.Leopard::new, .96f, 1.04f, 28, .34, 6, 2, Items.SALMON, 0xd6e4ef, 0x4a536c,
                SoundEvents.CAT_PURR, SoundEvents.CAT_HISS, SoundEvents.CAT_DEATH),
        WINTER_WOLF(SnowAnimal.Wolf::new, .81f, 1.10f, 26, .32, 5, 1, Items.BONE, 0x778da8, 0xadd6ff,
                SoundEvents.WOLF_AMBIENT, SoundEvents.WOLF_HURT, SoundEvents.WOLF_DEATH),
        MUSK_OX(SnowAnimal.Ox::new, 1.47f, 1.48f, 46, .22, 7, 5, Items.WHEAT, 0x54383b, 0xd2aa83,
                SoundEvents.COW_AMBIENT, SoundEvents.COW_HURT, SoundEvents.COW_DEATH),
        CLOUD_RAM(SnowAnimal.Ram::new, 1.05f, 1.29f, 20, .22, 0, 0, Items.WHEAT, 0xddd8fa, 0xaf8ac0,
                SoundEvents.SHEEP_AMBIENT, SoundEvents.SHEEP_HURT, SoundEvents.SHEEP_DEATH),
        DAWN_BEAR(SnowAnimal.Bear::new, 1.44f, 1.53f, 54, .24, 9, 3, Items.HONEYCOMB, 0xf4e3c8, 0xe5894d,
                SoundEvents.POLAR_BEAR_AMBIENT, SoundEvents.POLAR_BEAR_HURT, SoundEvents.POLAR_BEAR_DEATH),
        AURORA_CRANE(SnowAnimal.Crane::new, .70f, 1.57f, 14, .23, 0, 0, Items.WHEAT_SEEDS, 0xe8f6ee, 0x34b89a,
                SoundEvents.PARROT_AMBIENT, SoundEvents.PARROT_HURT, SoundEvents.PARROT_DEATH),
        ICE_SEAL(SnowAnimal.Seal::new, .94f, .74f, 18, .20, 0, 0, Items.SALMON, 0x9eb8ca, 0x4c6d95,
                SoundEvents.DOLPHIN_PLAY, SoundEvents.DOLPHIN_HURT, SoundEvents.DOLPHIN_DEATH),
        PINE_MARTEN(SnowAnimal.Marten::new, .55f, .55f, 10, .35, 0, 0, Items.EGG, 0x593934, 0xf39d47,
                SoundEvents.FOX_SNIFF, SoundEvents.FOX_HURT, SoundEvents.FOX_DEATH),
        QUARTZ_IBEX(SnowAnimal.Ibex::new, .90f, 1.37f, 24, .30, 4, 2, Items.BEETROOT, 0x967969, 0xfddee4,
                SoundEvents.GOAT_AMBIENT, SoundEvents.GOAT_HURT, SoundEvents.GOAT_DEATH);

        final String id = name().toLowerCase(Locale.ROOT);
        final float width, height;
        final int health, attack, armor, base, spots;
        final double speed;
        final Item food;
        final EntityType.EntityFactory<SnowAnimal> factory;
        final SoundEvent ambient, hurt, death;

        Kind(EntityType.EntityFactory<SnowAnimal> factory, float width, float height,
             int health, double speed, int attack, int armor, Item food, int base, int spots,
             SoundEvent ambient, SoundEvent hurt, SoundEvent death) {
            this.factory = factory;
            this.width = width;
            this.height = height;
            this.health = health;
            this.speed = speed;
            this.attack = attack;
            this.armor = armor;
            this.food = food;
            this.base = base;
            this.spots = spots;
            this.ambient = ambient;
            this.hurt = hurt;
            this.death = death;
        }
    }

    static final Map<Kind,RegistryObject<EntityType<SnowAnimal>>> TYPES = new EnumMap<>(Kind.class);
    public static final List<RegistryObject<Item>> EGGS;
    static {
        var eggs = new ArrayList<RegistryObject<Item>>();
        for (Kind kind : Kind.values()) {
            RegistryObject<EntityType<SnowAnimal>> entity = ENTITIES.register(kind.id,
                    () -> EntityType.Builder.of(kind.factory, MobCategory.CREATURE)
                            .sized(kind.width, kind.height).clientTrackingRange(8).build(MOD + ":" + kind.id));
            TYPES.put(kind, entity);
            eggs.add(ITEMS.register(kind.id + "_spawn_egg",
                    () -> new ForgeSpawnEggItem(entity, kind.base, kind.spots, new Item.Properties())));
        }
        EGGS = List.copyOf(eggs);
    }

    private Fauna() {}
    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        ITEMS.register(bus);
        bus.addListener(Fauna::attributes);
        bus.addListener(Fauna::placements);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        TYPES.forEach((kind, type) -> {
            var attributes = Mob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH,kind.health)
                    .add(Attributes.MOVEMENT_SPEED,kind.speed)
                    .add(Attributes.ARMOR,kind.armor);
            if (kind.attack > 0) attributes.add(Attributes.ATTACK_DAMAGE,kind.attack);
            if (kind == Kind.AURORA_CRANE) attributes.add(Attributes.FLYING_SPEED,.34);
            if (kind == Kind.MUSK_OX || kind == Kind.DAWN_BEAR)
                attributes.add(Attributes.ATTACK_KNOCKBACK,kind == Kind.MUSK_OX ? 2.5 : 1.25)
                        .add(Attributes.KNOCKBACK_RESISTANCE,.55);
            event.put(type.get(),attributes.build());
        });
    }

    private static void placements(SpawnPlacementRegisterEvent event) {
        TYPES.values().forEach(type -> event.register(type.get(), SpawnPlacements.Type.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Fauna::spawn, SpawnPlacementRegisterEvent.Operation.REPLACE));
    }

    private static boolean spawn(EntityType<?> type, ServerLevelAccessor world, MobSpawnType reason,
                                 BlockPos pos, RandomSource random) {
        if ((reason==MobSpawnType.NATURAL || reason==MobSpawnType.CHUNK_GENERATION)
                && world.getChunk(pos).getAllReferences().keySet().stream()
                .anyMatch(io.github.n1ming.iceworld.world.Palace.class::isInstance)) return false;
        BlockPos below = pos.below();
        var floor = world.getBlockState(below);
        return world.getFluidState(pos).isEmpty() && world.getRawBrightness(pos, 0) >= 8
                && !floor.is(BlockTags.LEAVES) && !floor.is(BlockTags.LOGS)
                && (floor.is(BlockTags.SNOW) || floor.isFaceSturdy(world, below, Direction.UP));
    }
}
