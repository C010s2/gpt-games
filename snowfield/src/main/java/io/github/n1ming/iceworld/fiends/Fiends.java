package io.github.n1ming.iceworld.fiends;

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
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class Fiends {
    static final String MOD = "ice_world";

    public enum Kind {
        // Width, height, health, damage, armor, speed, flight, shot interval, range, shell and accent.
        BASALT_KEEPER    (1.15f,2.65f,58,8,11,.22,false, 0, 0,0x32374c,0x5cedee),
        SHALE_MAW        (1.28f,1.24f,30,5, 4,.30,false, 0, 0,0x454158,0xfc856a),
        FISSURE_BEETLE   ( .95f, .78f,18,3, 8,.28,false, 0, 0,0x376674,0xaff585),
        SLAG_SHAMAN      ( .75f,2.01f,25,5, 3,.25,false,65,13,0x675988,0x59f6e8),
        GILT_HALBERDIER  ( .76f,2.24f,40,7, 9,.27,false, 0, 0,0x2c335e,0xe3b75c),
        VERMILION_ARCHER ( .68f,2.06f,26,4, 5,.26,false,51,19,0x8e2f46,0xf8d699),
        MIRROR_BLADE     ( .56f,1.44f,18,5, 2,.32,true,  0, 0,0x8fceeb,0x784e81),
        CLOCKWORK_CRAB   (1.14f, .90f,28,4, 8,.24,false, 0, 0,0x90533c,0xffbe50),
        SERAPH_GUARD     ( .86f,2.15f,42,6, 6,.28,true,  0, 0,0xf2faff,0x4c98ea),
        LUNAR_MOTH       ( .76f, .90f,16,3, 0,.27,true, 72,10,0x8175cf,0xfbf1a8),
        AURORA_JELLY     (1.07f,1.48f,24,4, 1,.23,true, 60, 9,0x2482a7,0xff9afe),
        PRISM_ORACLE     ( .83f,1.82f,32,6, 5,.22,true, 77,16,0x493978,0x85fff9);

        public final String id;
        final float width, height;
        final int health, damage, armor, interval, range;
        final double speed;
        final boolean flies;
        final int shell, accent;

        Kind(float width, float height, int health, int damage, int armor, double speed, boolean flies,
             int interval, int range, int shell, int accent) {
            this.id = name().toLowerCase(Locale.ROOT);
            this.width = width;
            this.height = height;
            this.health = health;
            this.damage = damage;
            this.armor = armor;
            this.speed = speed;
            this.flies = flies;
            this.interval = interval;
            this.range = range;
            this.shell = shell;
            this.accent = accent;
        }
    }

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD);
    private static final Map<Kind, RegistryObject<EntityType<CourtFiend>>> MOBS = new EnumMap<>(Kind.class);

    static {
        for (Kind k : Kind.values()) {
            MOBS.put(k, TYPES.register(k.id, () -> EntityType.Builder.<CourtFiend>of(
                        (type, level) -> new CourtFiend(type, level, k), MobCategory.MONSTER)
                    .sized(k.width, k.height).clientTrackingRange(8).updateInterval(2).build(MOD + ":" + k.id)));
        }
    }

    public static final List<RegistryObject<Item>> EGGS = Arrays.stream(Kind.values()).map(k ->
            ITEMS.<Item>register(k.id + "_spawn_egg",
                    () -> new ForgeSpawnEggItem(MOBS.get(k), k.shell, k.accent, new Item.Properties()))).toList();

    private Fiends() {}

    public static EntityType<CourtFiend> type(Kind kind) { return MOBS.get(kind).get(); }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        ITEMS.register(bus);
        bus.addListener(Fiends::attributes);
        bus.addListener(Fiends::placements);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        for (Kind k : Kind.values()) {
            var attributes = Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, k.health)
                    .add(Attributes.ATTACK_DAMAGE, k.damage).add(Attributes.ARMOR, k.armor)
                    .add(Attributes.MOVEMENT_SPEED, k.speed).add(Attributes.FOLLOW_RANGE, 26)
                    .add(Attributes.KNOCKBACK_RESISTANCE, k == Kind.BASALT_KEEPER ? .76 : k.armor * .032);
            if (k.flies) attributes.add(Attributes.FLYING_SPEED, k.speed * 1.3);
            event.put(type(k), attributes.build());
        }
    }

    private static void placements(SpawnPlacementRegisterEvent event) {
        for (Kind k : Kind.values()) {
            event.register(type(k), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Fiends::canSpawn, SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
    }

    private static boolean canSpawn(EntityType<?> type, ServerLevelAccessor level, MobSpawnType reason,
                                    BlockPos pos, RandomSource random) {
        if ((reason==MobSpawnType.NATURAL || reason==MobSpawnType.CHUNK_GENERATION)
                && level.getChunk(pos).getAllReferences().keySet().stream()
                .anyMatch(io.github.n1ming.iceworld.world.Palace.class::isInstance)) return false;
        BlockPos below = pos.below();
        var floor = level.getBlockState(below);
        return level.getDifficulty() != Difficulty.PEACEFUL && level.getFluidState(pos).isEmpty()
                && !floor.is(BlockTags.LEAVES)
                && (floor.is(BlockTags.SNOW) || floor.isFaceSturdy(level, below, Direction.UP))
                && Monster.isDarkEnoughToSpawn(level, pos, random);
    }
}
