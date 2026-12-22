package br.com.petrickfaria.stackpack.backpack;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

import java.util.List;

record BackpackUpgradeRecipe(ShapedRecipe shaped) implements CraftingRecipe {
    static final RecipeSerializer<BackpackUpgradeRecipe> SERIALIZER = new RecipeSerializer<>(
        ShapedRecipe.MAP_CODEC.xmap(BackpackUpgradeRecipe::new, BackpackUpgradeRecipe::shaped),
        ShapedRecipe.STREAM_CODEC.map(BackpackUpgradeRecipe::new, BackpackUpgradeRecipe::shaped));

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return shaped.matches(input, level);
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack result = shaped.assemble(input);
        for (ItemStack ingredient : input.items()) {
            if (ingredient.getItem() instanceof BackpackItem) {
                return ingredient.transmuteCopy(result.getItem(), 1);
            }
        }
        return result;
    }

    @Override
    public RecipeSerializer<BackpackUpgradeRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public String group() {
        return shaped.group();
    }

    @Override
    public boolean showNotification() {
        return shaped.showNotification();
    }

    @Override
    public CraftingBookCategory category() {
        return shaped.category();
    }

    @Override
    public PlacementInfo placementInfo() {
        return shaped.placementInfo();
    }

    @Override
    public List<RecipeDisplay> display() {
        return shaped.display();
    }
}
