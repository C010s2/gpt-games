package io.github.n1ming.iceworld.mining;

import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;

import java.util.function.Supplier;

/** Ore and storage blocks. The workshop already owns the refined materials. */
public final class Mining {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.BLOCK, IceWorld.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ITEM, IceWorld.ID);

    private Mining() {}

    public static void register(IEventBus bus) {
        metal("crag", Blocks.IRON_BLOCK, 0);
        metal("sunsteel", Blocks.GOLD_BLOCK, 0);
        metal("ember", Blocks.IRON_BLOCK, 3);
        gem("boreal", 2, 5, 2);
        gem("lunar", 3, 7, 4);

        // SnowWorld provides the shallow ore and the placeable starlight crystal.
        ore("deepslate_star_ice_ore", Blocks.DEEPSLATE_IRON_ORE, 0, 0, 5);
        storage("star_ice_block", Blocks.AMETHYST_BLOCK, 12);
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }

    private static void metal(String name, Block solid, int glow) {
        ore(name + "_ore", Blocks.IRON_ORE, 0, 0, glow);
        ore("deepslate_" + name + "_ore", Blocks.DEEPSLATE_IRON_ORE, 0, 0, glow);
        ITEMS.register("raw_" + name, () -> new Item(properties(name)));
        storage("raw_" + name + "_block", Blocks.RAW_IRON_BLOCK, glow);
        storage(name + "_block", solid, glow * 2);
    }

    private static void gem(String name, int minXp, int maxXp, int glow) {
        ore(name + "_ore", Blocks.DIAMOND_ORE, minXp, maxXp, glow);
        ore("deepslate_" + name + "_ore", Blocks.DEEPSLATE_DIAMOND_ORE, minXp, maxXp, glow);
        storage(name + "_block", Blocks.AMETHYST_BLOCK, glow * 2);
    }

    private static void ore(String name, Block source, int minXp, int maxXp, int glow) {
        block(name, () -> {
            var settings = settings(source, glow);
            return maxXp > 0 ? new DropExperienceBlock(UniformInt.of(minXp,maxXp),settings) : new Block(settings);
        });
    }

    private static void storage(String name, Block source, int glow) {
        block(name, () -> new Block(settings(source, glow).strength(5, 6)));
    }

    private static BlockBehaviour.Properties settings(Block source, int glow) {
        return BlockBehaviour.Properties.ofFullCopy(source).requiresCorrectToolForDrops().lightLevel(state -> glow);
    }

    private static Item.Properties properties(String name) {
        var properties = new Item.Properties();
        return name.contains("ember") ? properties.fireResistant() : properties;
    }

    private static void block(String name, Supplier<Block> factory) {
        var block = BLOCKS.register(name, factory);
        ITEMS.register(name, () -> new BlockItem(block.get(), properties(name)));
    }

    public static void items(CreativeModeTab.Output out) {
        for (var item : ITEMS.getEntries()) out.accept(item.get());
    }
}
