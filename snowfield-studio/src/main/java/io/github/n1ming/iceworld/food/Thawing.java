package io.github.n1ming.iceworld.food;

import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.ChatFormatting;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;

import java.util.List;

public final class Thawing {
    private Thawing() {}

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.BLOCK, IceWorld.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ITEM, IceWorld.ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE, IceWorld.ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.MENU, IceWorld.ID);
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.RECIPE_TYPE, IceWorld.ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER, IceWorld.ID);
    private static final String OVEN = "thawing_furnace";
    static final Supplier<ThawingFurnace> FURNACE = BLOCKS.register(OVEN, ThawingFurnace::new);
    static final Supplier<BlockEntityType<ThawingFurnace.Entity>> ENTITY = ENTITIES.register(OVEN,
            () -> BlockEntityType.Builder.of(ThawingFurnace.Entity::new, FURNACE.get()).build(null));
    static final Supplier<MenuType<ThawingFurnace.Menu>> MENU = MENUS.register(OVEN,
            () -> new MenuType<>(ThawingFurnace.Menu::new, FeatureFlags.DEFAULT_FLAGS));
    static final Supplier<RecipeType<ThawingRecipe>> TYPE = TYPES.register("thawing", () -> new RecipeType<>() {
        @Override public String toString() { return "ice_world:thawing"; }
    });
    static final Supplier<RecipeSerializer<ThawingRecipe>> SERIALIZER =
            SERIALIZERS.register("thawing", ThawingRecipe.Serializer::new);

    private static final TagKey<Block> HEAT = TagKey.create(Registries.BLOCK, IceWorld.id("heat_sources"));
    private static final TagKey<Item> RAW = TagKey.create(Registries.ITEM, IceWorld.id("raw_meat"));
    private static final TagKey<Item> FROZEN = TagKey.create(Registries.ITEM, IceWorld.id("frozen_meat"));

    public static void register(IEventBus bus) {
        ITEMS.register("frostroot_stew", () -> new Item(
                new Item.Properties().stacksTo(1).food(new FoodProperties.Builder()
                        .usingConvertsTo(Items.BOWL).nutrition(10).saturationModifier(.75f).build())));
        ITEMS.register(OVEN, () -> new BlockItem(FURNACE.get(), new Item.Properties()));
        // Raw and cooked hunger values track the size of each cut. Sheep and
        // hares use the game's existing meat, cooking recipes and nutrition.
        cuts(2, 4, "marmot", "squirrel", "mole", "toad_leg", "marten");
        cuts(2, 5, "wildfowl", "fox", "tortoise", "ray", "lynx");
        cuts(2, 6, "wolf", "leopard", "ibex", "alpaca", "seal", "shale_maw");
        cuts(3, 7, "venison", "bear", "walrus", "wyvern");
        cuts(3, 8, "yak", "musk_ox", "boar", "mammoth", "rhino");
        for (String cut : List.of("venison", "yak", "rabbit", "wildfowl", "leopard", "wolf", "musk_ox",
                "mutton", "seal", "ray", "alpaca", "mammoth", "rhino", "walrus", "wyvern")) {
            ITEMS.register("frozen_" + cut, FrozenMeat::new);
        }
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        TYPES.register(bus);
        SERIALIZERS.register(bus);
        NeoForge.EVENT_BUS.addListener(Thawing::heatDrops);
    }

    private static void cuts(int raw, int cooked, String... cuts) {
        for (String cut : cuts) {
            ITEMS.register("raw_" + cut, () -> new Item(new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(raw).saturationModifier(.3f).build())));
            ITEMS.register("cooked_" + cut, () -> new Item(new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(cooked).saturationModifier(cooked >= 7 ? .8f : .6f).build())));
        }
    }

    public static void items(CreativeModeTab.Output out) {
        ITEMS.getEntries().forEach(item -> out.accept(item.get()));
    }

    private static boolean hotKill(LivingEntity victim, DamageSource source) {
        if (victim.isOnFire() || source.is(DamageTypeTags.IS_FIRE)) return true;
        if (source.getDirectEntity() == null) return false;
        // Check the actual projectile. A bow in the shooter's hand can change in flight.
        if (source.getDirectEntity() != source.getEntity()) return source.getDirectEntity().isOnFire();
        return source.getDirectEntity() instanceof LivingEntity attacker
                && attacker.getMainHandItem().getEnchantmentLevel(attacker.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.FIRE_ASPECT)) > 0;
    }

    private static void heatDrops(LivingDropsEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel level) || victim instanceof Player
                || !hotKill(victim, event.getSource())) return;
        for (ItemEntity drop : event.getDrops()) {
            ItemStack input = drop.getItem();
            // Exactly one thermal step. Thawing never cooks the same stack again.
            if (input.is(FROZEN)) convertDrop(level, drop, TYPE.get());
            else if (input.is(RAW)) convertDrop(level, drop, RecipeType.SMELTING);
        }
    }

    private static ItemStack heat(Level level, ItemStack input, RecipeType<? extends AbstractCookingRecipe> type) {
        var container = new SingleRecipeInput(input);
        return level.getRecipeManager().getRecipeFor(type, container, level)
                .map(recipe -> recipe.value().assemble(container, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static boolean convertDrop(ServerLevel level, ItemEntity drop, RecipeType<? extends AbstractCookingRecipe> type) {
        ItemStack input = drop.getItem();
        ItemStack output = heat(level, input, type);
        if (output.isEmpty() || output.getCount() * input.getCount() > output.getMaxStackSize()) return false;
        output.setCount(output.getCount() * input.getCount());
        drop.setItem(output);
        return true;
    }

    private static boolean hotBlock(ServerLevel level, BlockPos pos) {
        if (!level.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) return false;
        BlockState state = level.getBlockState(pos);
        return state.is(HEAT) && state.getOptionalValue(BlockStateProperties.LIT).orElse(true);
    }

    private static boolean nearHeat(ServerLevel level, ItemEntity drop) {
        BlockPos pos = drop.blockPosition();
        if (drop.isOnFire() || hotBlock(level, pos)) return true;
        for (Direction direction : Direction.values())
            if (hotBlock(level, pos.relative(direction))) return true;
        return false;
    }

    private static void steam(ServerLevel level, double x, double y, double z) {
        level.playSound(null, x, y, z, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, .22f, 1.65f);
        level.sendParticles(ParticleTypes.CLOUD, x, y, z, 5, .13, .09, .13, .018);
    }

    private static final class FrozenMeat extends Item {
        private static final String WARMTH = "ice_world:thawing_ticks";
        private static final int MINUTE = 20 * 60;

        FrozenMeat() {
            super(new Properties().food(new FoodProperties.Builder().nutrition(1).saturationModifier(.1f)
                    .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, MINUTE), 1)
                    .effect(() -> new MobEffectInstance(MobEffects.WEAKNESS, MINUTE), 1).build()));
        }

        @Override
        public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext level, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("tip.ice_world.frozen").withStyle(ChatFormatting.AQUA));
            lines.add(Component.translatable("tip.ice_world.thaw").withStyle(ChatFormatting.GRAY));
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack input = player.getItemInHand(hand);
            InteractionHand other = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            ItemStack weapon = player.getItemInHand(other);
            if (!player.isShiftKeyDown() || weapon.getEnchantmentLevel(player.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.FIRE_ASPECT)) < 1)
                return super.use(level, player, hand);
            ItemStack result = heat(level, input, TYPE.get());
            if (result.isEmpty()) return InteractionResultHolder.fail(input);
            if (level instanceof ServerLevel server) {
                weapon.hurtAndBreak(1, player, net.minecraft.world.entity.LivingEntity.getSlotForHand(other));
                steam(server, player.getX(), player.getY() + 1, player.getZ());
                player.getCooldowns().addCooldown(this, 5);
                input = ItemUtils.createFilledResult(input, player, result);
            }
            return InteractionResultHolder.sidedSuccess(input, level.isClientSide);
        }

        @Override
        public boolean onEntityItemUpdate(ItemStack stack, ItemEntity drop) {
            // Only loose frozen food is sampled. Never poll player inventories.
            if (!(drop.level() instanceof ServerLevel level) || (drop.tickCount + drop.getId()) % 10 != 0) return false;
            var data = drop.getPersistentData();
            if (!nearHeat(level, drop)) {
                data.remove(WARMTH);
                return false;
            }
            int ticks = data.getInt(WARMTH) + 10;
            if (ticks < 100 && !drop.isOnFire()) {
                data.putInt(WARMTH, ticks);
            } else {
                data.remove(WARMTH);
                if (convertDrop(level, drop, TYPE.get())) steam(level, drop.getX(), drop.getY(), drop.getZ());
            }
            return false;
        }
    }
}
