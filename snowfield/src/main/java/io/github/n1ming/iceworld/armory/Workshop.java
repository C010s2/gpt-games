package io.github.n1ming.iceworld.armory;

import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.*;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

import static io.github.n1ming.iceworld.armory.Armory.ForgeSet;

/** Standard tools use vanilla actions, mining rules, enchantments and material repairs. */
public final class Workshop {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, IceWorld.ID);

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
        var tag = BlockTags.create(IceWorld.id("needs_" + set.id + "_tool"));
        var tier = TierSortingRegistry.registerTier(
                new ForgeTier(level, uses, speed, damage, set.getEnchantmentValue(), tag, set::getRepairIngredient),
                IceWorld.id(set.id), List.of(level == 2 ? Tiers.IRON : Tiers.DIAMOND),
                List.of(level == 2 ? Tiers.DIAMOND : Tiers.NETHERITE));
        ITEMS.register(set.id + "_sword", () -> new SwordItem(tier, 3, -2.4f, properties(set)));
        ITEMS.register(set.id + "_pickaxe", () -> new PickaxeItem(tier, 1, -2.8f, properties(set)));
        ITEMS.register(set.id + "_axe", () -> new AxeItem(tier, 6f, -3.1f, properties(set)));
        ITEMS.register(set.id + "_shovel", () -> new ShovelItem(tier, 1.5f, -3f, properties(set)));
        ITEMS.register(set.id + "_hoe", () -> new HoeItem(tier, -damage, level == 2 ? -1f : 0f, properties(set)));
    }

    private static Item.Properties properties(ForgeSet set) {
        var properties = new Item.Properties();
        return set == ForgeSet.EMBER ? properties.fireResistant() : properties;
    }

    public static void items(CreativeModeTab.Output out) {
        for (RegistryObject<Item> item : ITEMS.getEntries()) out.accept(item.get());
    }
}
