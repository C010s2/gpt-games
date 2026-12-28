package io.github.n1ming.iceworld.food;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

/** The regular cooking format, with a separate recipe type and no smelter book entries. */
final class ThawingRecipe extends AbstractCookingRecipe {
    private final SmeltingRecipe data;

    private ThawingRecipe(SmeltingRecipe data) {
        super(Thawing.TYPE.get(), data.getId(), data.getGroup(), data.category(),
                data.getIngredients().get(0), data.getResultItem(RegistryAccess.EMPTY),
                data.getExperience(), data.getCookingTime());
        this.data = data;
    }

    @Override public ItemStack getToastSymbol() { return new ItemStack(Thawing.FURNACE.get()); }
    @Override public RecipeSerializer<?> getSerializer() { return Thawing.SERIALIZER.get(); }
    @Override public boolean isSpecial() { return true; }

    // Keep Forge's smelting ingredient / result handling, including tag support.
    static final class Serializer implements RecipeSerializer<ThawingRecipe> {
        @Override public ThawingRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new ThawingRecipe(SMELTING_RECIPE.fromJson(id, json));
        }
        @Override public ThawingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            SmeltingRecipe data = SMELTING_RECIPE.fromNetwork(id, buf);
            return data == null ? null : new ThawingRecipe(data);
        }
        @Override public void toNetwork(FriendlyByteBuf buf, ThawingRecipe recipe) {
            SMELTING_RECIPE.toNetwork(buf, recipe.data);
        }
    }
}
