package io.github.n1ming.iceworld.flora;

import io.github.n1ming.iceworld.world.SnowWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;

import java.util.function.Supplier;

import static net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy;

/** The nursery and sawmill share the logs and mature plants already used by world generation. */
public final class Flora {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.BLOCK, "ice_world");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ITEM, "ice_world");

    private static final Supplier<Block> STRIPPED_LOG = wood("stripped_rime_log",
            () -> new RotatedPillarBlock(ofFullCopy(Blocks.STRIPPED_SPRUCE_LOG)));
    private static final Supplier<Block> STRIPPED_WOOD = wood("stripped_rime_wood",
            () -> new RotatedPillarBlock(ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD)));
    private static final Supplier<Block> FROSTROOT;

    static {
        wood("rime_wood", () -> new RimePillar(ofFullCopy(Blocks.SPRUCE_WOOD), STRIPPED_WOOD));
        wood("rime_stairs", () -> new StairBlock(SnowWorld.RIME_PLANKS.get().defaultBlockState(),
                ofFullCopy(Blocks.SPRUCE_STAIRS)){});
        wood("rime_slab", () -> new SlabBlock(ofFullCopy(Blocks.SPRUCE_SLAB)));
        wood("rime_fence", () -> new FenceBlock(ofFullCopy(Blocks.SPRUCE_FENCE)));
        wood("rime_fence_gate", () -> new FenceGateBlock(WoodType.SPRUCE,ofFullCopy(Blocks.SPRUCE_FENCE_GATE)));
        wood("rime_door", () -> new DoorBlock(BlockSetType.SPRUCE,ofFullCopy(Blocks.SPRUCE_DOOR)){});
        wood("rime_trapdoor", () -> new TrapDoorBlock(BlockSetType.SPRUCE,ofFullCopy(Blocks.SPRUCE_TRAPDOOR)){});
        wood("rime_button", () -> new ButtonBlock(BlockSetType.SPRUCE,30,ofFullCopy(Blocks.SPRUCE_BUTTON)){});
        wood("rime_pressure_plate", () -> new PressurePlateBlock(BlockSetType.SPRUCE,ofFullCopy(Blocks.SPRUCE_PRESSURE_PLATE)){});






        seed("rime_seeds", SnowWorld.RIME_SAPLING);
        seed("aurora_seeds", SnowWorld.AURORA_BLOOM);
        seed("hoarfrost_seeds", SnowWorld.HOARFROST_FERN);
        FROSTROOT = seed("frostroot_seeds", null);
        ITEMS.register("frostroot", () -> new Item(new Item.Properties()
                .food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4F).build())));
    }

    private Flora() {}

    private static Supplier<Block> wood(String name, Supplier<Block> constructor) {
        Supplier<Block> block = BLOCKS.register(name, constructor);
        ITEMS.register(name, () -> block.get() instanceof DoorBlock
                ? new DoubleHighBlockItem(block.get(), new Item.Properties())
                : new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    private static Supplier<Block> seed(String name, Supplier<Block> mature) {
        Supplier<Block> block = BLOCKS.register(name, () -> new Sprout(mature));
        ITEMS.register(name, () -> new ItemNameBlockItem(block.get(), new Item.Properties()));
        return block;
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        bus.addListener(Flora::compost);
    }

    public static void items(CreativeModeTab.Output out) {
        ITEMS.getEntries().forEach(item -> out.accept(item.get()));
    }

    private static void compost(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            for (var item : ITEMS.getEntries()) {
                if (item.get() instanceof ItemNameBlockItem) ComposterBlock.COMPOSTABLES.put(item.get(), 0.3F);
                else if (item.get().getDefaultInstance().has(net.minecraft.core.component.DataComponents.FOOD)) ComposterBlock.COMPOSTABLES.put(item.get(), 0.65F);
            }
            ComposterBlock.COMPOSTABLES.put(SnowWorld.RIME_LEAVES.get().asItem(), 0.3F);
            ComposterBlock.COMPOSTABLES.put(SnowWorld.RIME_SAPLING.get().asItem(), 0.3F);
            ComposterBlock.COMPOSTABLES.put(SnowWorld.HOARFROST_FERN.get().asItem(), 0.65F);
            ComposterBlock.COMPOSTABLES.put(SnowWorld.AURORA_BLOOM.get().asItem(), 0.65F);
        });
    }

    public static Block rimeLog() {
        return new RimePillar(ofFullCopy(Blocks.SPRUCE_LOG), STRIPPED_LOG);
    }

    public static BlockState matureFrostroot() {
        return FROSTROOT.get().defaultBlockState().setValue(Sprout.AGE, 2);
    }

    private static final class RimePillar extends RotatedPillarBlock {
        private final Supplier<Block> stripped;

        RimePillar(BlockBehaviour.Properties properties, Supplier<Block> stripped) {
            super(properties);
            this.stripped = stripped;
        }

        @Override
        public BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility action, boolean simulate) {
            if (action == ItemAbilities.AXE_STRIP && context.getItemInHand().canPerformAction(action)) {
                return stripped.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            }
            return super.getToolModifiedState(state, context, action, simulate);
        }
    }

    /** The three nursery species turn into existing blocks. Frostroot stays at age 2 until harvested. */
    private static final class Sprout extends SnowWorld.SnowPlant implements BonemealableBlock {
        private static final IntegerProperty AGE = BlockStateProperties.AGE_2;
        private static final VoxelShape[] SHAPES = {
                Block.box(5, 0, 5, 11, 4, 11), Block.box(4, 0, 4, 12, 7, 12), Block.box(3, 0, 3, 13, 10, 13)
        };
        private final Supplier<Block> mature;

        Sprout(Supplier<Block> mature) {
            super(0, 4, true);
            this.mature = mature;
            registerDefaultState(stateDefinition.any().setValue(AGE, 0));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(AGE);
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
            return SHAPES[state.getValue(AGE)];
        }

        private boolean canGrow(BlockState state) {
            return state.getValue(AGE) < 2 || mature != null;
        }

        private void grow(ServerLevel world, BlockPos pos, BlockState state, int steps) {
            int age = state.getValue(AGE) + steps;
            BlockState next = age > 2 && mature != null ? mature.get().defaultBlockState()
                    : state.setValue(AGE, Math.min(2, age));
            world.setBlock(pos, next, Block.UPDATE_ALL);
        }

        @Override
        public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
            if (canGrow(state) && world.getMaxLocalRawBrightness(pos.above()) >= 9
                    && CommonHooks.canCropGrow(world, pos, state, random.nextInt(3) == 0)) {
                grow(world, pos, state, 1);
                CommonHooks.fireCropGrowPost(world, pos, state);
            }
        }

        @Override
        public boolean isValidBonemealTarget(LevelReader world, BlockPos pos, BlockState state) {
            return canGrow(state);
        }

        @Override
        public boolean isBonemealSuccess(Level world, RandomSource random, BlockPos pos, BlockState state) {
            return true;
        }

        @Override
        public void performBonemeal(ServerLevel world, RandomSource random, BlockPos pos, BlockState state) {
            grow(world, pos, state, 1 + random.nextInt(2));
        }
    }
}
