package io.github.n1ming.iceworld.food;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;

/** Same fuel, inventory, XP, hopper sides, block removal and save format as a furnace. */
final class ThawingFurnace extends FurnaceBlock {
    ThawingFurnace() {
        super(Properties.ofFullCopy(Blocks.FURNACE));
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(pos, state);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                           BlockEntityType<T> type) {
        return createFurnaceTicker(level, type, Thawing.ENTITY.get());
    }

    @Override protected void openContainer(Level level, BlockPos pos, Player player) {
        if (level.getBlockEntity(pos) instanceof Entity oven) player.openMenu(oven);
    }

    static final class Entity extends AbstractFurnaceBlockEntity {
        Entity(BlockPos pos, BlockState state) {
            super(Thawing.ENTITY.get(), pos, state, Thawing.TYPE.get());
        }

        @Override protected Component getDefaultName() { return Thawing.FURNACE.get().getName(); }
        // A furnace normally infers this denominator from the next fuel stack
        // at load time. Persist it even when the last piece has been consumed.
        @Override protected void saveAdditional(CompoundTag tag,net.minecraft.core.HolderLookup.Provider registry) {
            super.saveAdditional(tag,registry);
            tag.putInt("FuelDuration", dataAccess.get(DATA_LIT_DURATION));
        }

        @Override public void loadAdditional(CompoundTag tag,net.minecraft.core.HolderLookup.Provider registry) {
            super.loadAdditional(tag,registry);
            if (tag.contains("FuelDuration")) dataAccess.set(DATA_LIT_DURATION, tag.getInt("FuelDuration"));
        }

        @Override protected AbstractContainerMenu createMenu(int id, Inventory player) {
            return new Menu(id, player, this, dataAccess);
        }

        @Override public boolean canPlaceItem(int slot, ItemStack stack) {
            if (slot != SLOT_INPUT) return super.canPlaceItem(slot, stack);
            return level != null && level.getRecipeManager().getRecipeFor(Thawing.TYPE.get(),
                    new net.minecraft.world.item.crafting.SingleRecipeInput(stack), level).isPresent();
        }
    }

    static final class Menu extends AbstractFurnaceMenu {
        Menu(int id, Inventory player) {
            super(Thawing.MENU.get(), Thawing.TYPE.get(), RecipeBookType.FURNACE, id, player);
        }

        Menu(int id, Inventory player, Entity oven, ContainerData data) {
            super(Thawing.MENU.get(), Thawing.TYPE.get(), RecipeBookType.FURNACE, id, player, oven, data);
        }
    }
}
