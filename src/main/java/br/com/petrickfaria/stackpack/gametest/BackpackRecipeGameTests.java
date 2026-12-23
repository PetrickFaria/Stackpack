package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackItem;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import net.minecraftforge.gametest.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.gametest.GameTestNamespace;
import net.minecraftforge.gametest.GameTestDontPrefix;

@GameTestNamespace(Stackpack.ID)
@GameTestDontPrefix
public final class BackpackRecipeGameTests {
    private BackpackRecipeGameTests() {}

    @GameTest(structure = "empty")
    public static void leather(GameTestHelper helper) {
        CraftingContainer grid = newGrid();
        for (int slot = 0; slot < grid.getContainerSize(); slot++) {
            grid.setItem(slot, new ItemStack(Items.LEATHER));
        }
        grid.setItem(1, new ItemStack(Items.STRING));
        grid.setItem(4, new ItemStack(Items.CHEST));
        craftAndConsume(helper, grid, Backpacks.LEATHER.get(), 25);
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void iron(GameTestHelper helper) {
        shapedUpgrade(helper, Backpacks.LEATHER.get(), Items.IRON_INGOT, Backpacks.IRON.get(), 50);
    }

    @GameTest(structure = "empty")
    public static void gold(GameTestHelper helper) {
        shapedUpgrade(helper, Backpacks.IRON.get(), Items.GOLD_INGOT, Backpacks.GOLD.get(), 75);
    }

    @GameTest(structure = "empty")
    public static void emerald(GameTestHelper helper) {
        shapedUpgrade(helper, Backpacks.GOLD.get(), Items.EMERALD, Backpacks.EMERALD.get(), 100);
    }

    @GameTest(structure = "empty")
    public static void diamond(GameTestHelper helper) {
        shapedUpgrade(helper, Backpacks.EMERALD.get(), Items.DIAMOND, Backpacks.DIAMOND.get(), 125);
    }

    @GameTest(structure = "empty")
    public static void netherite(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        SmithingMenu menu = new SmithingMenu(0, player.getInventory());
        ItemStack previous = namedBackpack(Backpacks.DIAMOND.get());
        var expectedTag = previous.getComponentsPatch();
        menu.getSlot(1).set(previous);
        menu.getSlot(2).set(new ItemStack(Items.NETHERITE_INGOT, 2));
        ItemStack result = menu.getSlot(3).remove(1);
        checkOutput(helper, result, Backpacks.NETHERITE.get(), 150);
        require(helper, expectedTag.equals(result.getComponentsPatch()), "Smithing must preserve backpack data");
        require(helper, result.has(DataComponents.DAMAGE_RESISTANT), "Netherite must resist fire");
        menu.getSlot(3).onTake(player, result);
        require(helper, menu.getSlot(1).getItem().isEmpty() && menu.getSlot(2).getItem().getCount() == 1,
            "Smithing must consume one base and one ingot");
        require(helper, menu.getSlot(3).getItem().isEmpty(), "Cannot take a second result without a new base");
        helper.succeed();
    }

    private static void shapedUpgrade(GameTestHelper helper, BackpackItem previous, Item material,
                                      BackpackItem next, int capacity) {
        CraftingContainer grid = newGrid();
        for (int slot = 0; slot < grid.getContainerSize(); slot++) {
            grid.setItem(slot, new ItemStack(slot % 2 == 0 ? Items.LEATHER : material));
        }
        ItemStack base = namedBackpack(previous);
        var expected = base.getComponentsPatch();
        grid.setItem(4, base);

        ItemStack result = craftAndConsume(helper, grid, next, capacity);
        require(helper, expected.equals(result.getComponentsPatch()), "The upgrade must preserve all backpack tags");
        helper.succeed();
    }

    private static ItemStack craftAndConsume(GameTestHelper helper, CraftingContainer grid,
                                             BackpackItem expected, int capacity) {
        var recipes = helper.getLevel().getServer().getRecipeManager();
        var recipe = recipes.getRecipeFor(RecipeType.CRAFTING, grid.asCraftInput(), helper.getLevel()).orElseThrow();
        ItemStack output = recipe.value().assemble(grid.asCraftInput(), helper.getLevel().registryAccess());
        checkOutput(helper, output, expected, capacity);
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ResultContainer result = new ResultContainer();
        result.setRecipeUsed(recipe);
        result.setItem(0, output);
        ResultSlot slot = new ResultSlot(player, grid, result, 0, 0, 0);
        ItemStack taken = slot.remove(1);
        slot.onTake(player, taken);

        require(helper, grid.isEmpty(), "Crafting must consume all nine ingredients");
        require(helper, result.isEmpty(), "Crafting must remove the result from the slot");
        require(helper, recipes.getRecipeFor(RecipeType.CRAFTING, grid.asCraftInput(), helper.getLevel()).isEmpty(),
            "The recipe cannot produce a second result without ingredients");
        return taken;
    }

    private static void checkOutput(GameTestHelper helper, ItemStack stack, BackpackItem expected, int capacity) {
        require(helper, stack.is(expected) && stack.getCount() == 1, "Incorrect backpack recipe output");
        require(helper, expected.capacity() == capacity && stack.getMaxStackSize() == 1,
            "Unexpected backpack capacity or stack limit");
    }

    private static ItemStack namedBackpack(BackpackItem item) {
        ItemStack base = new ItemStack(item);
        base.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Test Backpack"));
        GameTestSupport.setPayload(base, new ItemStack(Items.ENDER_PEARL, 150));
        return base;
    }

    private static CraftingContainer newGrid() {
        return new TransientCraftingContainer(new AbstractContainerMenu(null, 0) {
            @Override
            public ItemStack quickMoveStack(Player player, int slot) {
                return ItemStack.EMPTY;
            }

            @Override
            public boolean stillValid(Player player) {
                return true;
            }
        }, 3, 3);
    }

    private static void require(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
