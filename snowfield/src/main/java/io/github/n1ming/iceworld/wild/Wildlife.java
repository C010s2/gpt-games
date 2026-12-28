package io.github.n1ming.iceworld.wild;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public final class Wildlife {
    static final String MOD = "ice_world";
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD);

    static final RegistryObject<EntityType<Herd.Stag>> STAG = mob("rime_stag", Herd.Stag::new, MobCategory.CREATURE, .95f, 1.75f);
    static final RegistryObject<EntityType<Herd.Marmot>> MARMOT = mob("amber_marmot", Herd.Marmot::new, MobCategory.CREATURE, .65f, .65f);
    static final RegistryObject<EntityType<Herd.Owl>> OWL = mob("lantern_owl", Herd.Owl::new, MobCategory.CREATURE, .65f, .85f);
    static final RegistryObject<EntityType<Herd.Yak>> YAK = mob("glacier_yak", Herd.Yak::new, MobCategory.CREATURE, 1.45f, 1.60f);
    static final RegistryObject<EntityType<Predators.Hound>> HOUND = mob("shard_hound", Predators.Hound::new, MobCategory.MONSTER, .95f, 1.0f);
    static final RegistryObject<EntityType<Predators.Wraith>> WRAITH = mob("drift_wraith", Predators.Wraith::new, MobCategory.MONSTER, .85f, 1.85f);

    public static final List<RegistryObject<Item>> EGGS = List.of(
            egg(STAG, 0x987554, 0x85edf6), egg(MARMOT, 0xc37736, 0xffddb0),
            egg(OWL, 0x364368, 0xffc456), egg(YAK, 0x534452, 0xdbeeed),
            egg(HOUND, 0x20253d, 0x52c3ec), egg(WRAITH, 0x6f7ebb, 0xb1fff6));

    private Wildlife() {}

    private static <T extends Mob> RegistryObject<EntityType<T>> mob(
            String name, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, category)
                .sized(width, height).clientTrackingRange(8).build(MOD + ":" + name));
    }

    private static <T extends Mob> RegistryObject<Item> egg(RegistryObject<EntityType<T>> type, int base, int spots) {
        return ITEMS.register(type.getId().getPath() + "_spawn_egg",
                () -> new ForgeSpawnEggItem(type, base, spots, new Item.Properties()));
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        ITEMS.register(bus);
        bus.addListener(Wildlife::attributes);
        bus.addListener(Wildlife::spawns);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(STAG.get(), Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE, 24)
                .add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, .30).build());
        event.put(MARMOT.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10)
                .add(Attributes.MOVEMENT_SPEED, .24).build());
        event.put(OWL.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 12)
                .add(Attributes.MOVEMENT_SPEED, .22).add(Attributes.FLYING_SPEED, .36).build());
        event.put(YAK.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 42)
                .add(Attributes.MOVEMENT_SPEED, .22).add(Attributes.ARMOR, 4)
                .add(Attributes.KNOCKBACK_RESISTANCE, .6).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.ATTACK_KNOCKBACK, 2).build());
        event.put(HOUND.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 24)
                .add(Attributes.MOVEMENT_SPEED, .30).add(Attributes.FOLLOW_RANGE, 28)
                .add(Attributes.ATTACK_DAMAGE, 5).build());
        event.put(WRAITH.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 28)
                .add(Attributes.MOVEMENT_SPEED, .20).add(Attributes.FLYING_SPEED, .23)
                .add(Attributes.FOLLOW_RANGE, 26).build());
    }

    private static void spawns(SpawnPlacementRegisterEvent event) {
        place(event, STAG.get());
        place(event, MARMOT.get());
        place(event, OWL.get());
        place(event, YAK.get());
        place(event, HOUND.get());
        place(event, WRAITH.get());
    }

    private static <T extends Mob> void place(SpawnPlacementRegisterEvent event, EntityType<T> type) {
        // A partial snow layer can fail vanilla's full-block floor check. Check footing ourselves.
        event.register(type, SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Wildlife::canSpawn, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private static boolean canSpawn(EntityType<?> type, ServerLevelAccessor level, MobSpawnType reason,
                                    BlockPos pos, RandomSource random) {
        if ((reason==MobSpawnType.NATURAL || reason==MobSpawnType.CHUNK_GENERATION)
                && level.getChunk(pos).getAllReferences().keySet().stream()
                .anyMatch(io.github.n1ming.iceworld.world.Palace.class::isInstance)) return false;
        BlockPos below = pos.below();
        BlockState floor = level.getBlockState(below);
        if (floor.is(BlockTags.LEAVES) || !level.getFluidState(pos).isEmpty()
                || !(floor.is(BlockTags.SNOW) || floor.isFaceSturdy(level, below, Direction.UP))) return false;
        if (type.getCategory() == MobCategory.MONSTER) {
            return level.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(level, pos, random);
        }
        return level.getRawBrightness(pos, 0) >= 8;
    }
}
