package br.com.petrickfaria.stackpack.backpack;

import com.google.gson.JsonObject;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraftforge.registries.ForgeRegistries;

final class BackpackUpgradeRecipe extends ShapedRecipe {
    private BackpackUpgradeRecipe(ShapedRecipe shaped) {
        super(shaped.getId(), shaped.getGroup(), shaped.getWidth(), shaped.getHeight(),
            shaped.getIngredients(), shaped.getResultItem());
    }

    @Override
    public ItemStack assemble(CraftingContainer grid) {
        ItemStack result = super.assemble(grid);
        for (int slot = 0; slot < grid.getContainerSize(); slot++) {
            ItemStack ingredient = grid.getItem(slot);
            if (ingredient.getItem() instanceof BackpackItem) {
                CompoundTag data = ingredient.save(new CompoundTag());
                data.putString("id", ForgeRegistries.ITEMS.getKey(result.getItem()).toString());
                data.putByte("Count", (byte) 1);
                return ItemStack.of(data);
            }
        }
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Backpacks.UPGRADE.get();
    }

    static final class Serializer extends ShapedRecipe.Serializer {
        @Override
        public ShapedRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new BackpackUpgradeRecipe(super.fromJson(id, json));
        }

        @Override
        public ShapedRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new BackpackUpgradeRecipe(super.fromNetwork(id, buffer));
        }
    }
}
