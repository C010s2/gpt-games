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
        super(Thawing.TYPE.get(), data.getGroup(), data.category(),
                data.getIngredients().get(0), data.getResultItem(RegistryAccess.EMPTY),
                data.getExperience(), data.getCookingTime());
        this.data = data;
    }

    @Override public ItemStack getToastSymbol() { return new ItemStack(Thawing.FURNACE.get()); }
    @Override public RecipeSerializer<?> getSerializer() { return Thawing.SERIALIZER.get(); }
    @Override public boolean isSpecial() { return true; }

    static final class Serializer implements RecipeSerializer<ThawingRecipe> {
        @Override public com.mojang.serialization.MapCodec<ThawingRecipe> codec(){
            return SMELTING_RECIPE.codec().xmap(ThawingRecipe::new,recipe->recipe.data);
        }
        @Override public net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf,ThawingRecipe> streamCodec(){
            return SMELTING_RECIPE.streamCodec().map(ThawingRecipe::new,recipe->recipe.data);
        }











    }
}
