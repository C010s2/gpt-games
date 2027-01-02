package io.github.n1ming.iceworld.armory;

import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.*;


import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;

import java.util.List;

import static io.github.n1ming.iceworld.armory.Armory.ForgeSet;

/** Standard tools use vanilla actions, mining rules, enchantments and material repairs. */
public final class Workshop {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ITEM, IceWorld.ID);

    private Workshop() {}

    public static void register(IEventBus bus) {
        ITEMS.register("royal_crystal_rod", () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        tools(ForgeSet.CRAG,     2,  760,  6.5f, 2);
        tools(ForgeSet.SUNSTEEL, 2,  536, 10.5f, 2);
        tools(ForgeSet.BOREAL,   3, 1560,  8.0f, 3);
        tools(ForgeSet.EMBER,    3, 1840,  8.5f, 4);
        tools(ForgeSet.LUNAR,    3, 1290,  9.0f, 3);
        ITEMS.register(bus);
    }

    private static void tools(ForgeSet set, int level, int uses, float speed, int damage) {
        var tier=new net.neoforged.neoforge.common.SimpleTier(
            level==2 ? BlockTags.INCORRECT_FOR_IRON_TOOL : BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
            uses,speed,damage,set.getEnchantmentValue(),set::getRepairIngredient);




        ITEMS.register(set.id + "_sword", () -> new SwordItem(tier, properties(set).attributes(SwordItem.createAttributes(tier, 3, -2.4f))));
        ITEMS.register(set.id + "_pickaxe", () -> new PickaxeItem(tier, properties(set).attributes(PickaxeItem.createAttributes(tier, 1, -2.8f))));
        ITEMS.register(set.id + "_axe", () -> new AxeItem(tier, properties(set).attributes(AxeItem.createAttributes(tier, 6f, -3.1f))));
        ITEMS.register(set.id + "_shovel", () -> new ShovelItem(tier, properties(set).attributes(ShovelItem.createAttributes(tier, 1.5f, -3f))));
        ITEMS.register(set.id + "_hoe", () -> new HoeItem(tier, properties(set).attributes(HoeItem.createAttributes(tier, -damage, level == 2 ? -1f : 0f))));
    }

    private static Item.Properties properties(ForgeSet set) {
        var properties = new Item.Properties();
        return set == ForgeSet.EMBER ? properties.fireResistant() : properties;
    }

    public static void items(CreativeModeTab.Output out) {
        for (var item : ITEMS.getEntries()) out.accept(item.get());
    }
}
