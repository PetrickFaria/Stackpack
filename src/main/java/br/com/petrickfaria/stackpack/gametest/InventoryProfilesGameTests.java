package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import br.com.petrickfaria.stackpack.compat.InventoryProfilesSort;
import net.minecraftforge.gametest.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestNamespace;
import net.minecraftforge.gametest.GameTestDontPrefix;

import java.util.ArrayList;
import java.util.List;

@GameTestNamespace(Stackpack.ID)
@GameTestDontPrefix
public final class InventoryProfilesGameTests {
    private InventoryProfilesGameTests() {}

    @GameTest(structure = "empty")
    public static void sortPlanningUsesEachPlayerTierAndProtectsSpecialSlots(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.containerMenu = player.inventoryMenu;
        var tiers = List.of(Backpacks.LEATHER, Backpacks.IRON, Backpacks.GOLD, Backpacks.EMERALD,
            Backpacks.DIAMOND, Backpacks.NETHERITE);
        for (int tier = -1; tier < tiers.size(); tier++) {
            var equipment = tier < 0 ? ItemStack.EMPTY : new ItemStack(tiers.get(tier).get());
            BackpackWearer.equipment(player).setItem(0, equipment);
            int limit = tier < 0 ? 10 : tiers.get(tier).get().capacity();
            try {
                require(helper, InventoryProfilesSort.begin(player, player.inventoryMenu), "Expected a sort plan");
                InventoryProfilesSort.readLocks(List.of(0, 10));
                List<Integer> selected = InventoryProfilesSort.select(List.of(5, 9, 10, 36, 37, 45, 46));
                require(helper, selected.equals(List.of(9, 37)), "Protected slots must stay outside the plan");
                require(helper, InventoryProfilesSort.limit(64) == limit && InventoryProfilesSort.limit(16) == limit
                    && InventoryProfilesSort.limit(1) == 1, "The plan must use the equipped capacity and preserve tools");
                InventoryProfilesSort.checkClick(9);
                require(helper, InventoryProfilesSort.canExecute(), "Selected slots must be clickable");
                InventoryProfilesSort.checkClick(46);
                require(helper, !InventoryProfilesSort.canExecute(), "An equipment click must reject the entire plan");
            } finally {
                InventoryProfilesSort.end();
            }
            require(helper, InventoryProfilesSort.limit(64) == 64, "The planner's capacity must be scoped to the sort");
        }
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void sortPlanningSeparatesPlayerAndStorageAndProtectsFilters(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        BackpackWearer.equipment(player).setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
        SimpleContainer storage = new SimpleContainer(27) {
            @Override
            public boolean canPlaceItem(int slot, ItemStack stack) {
                return slot != 1 || stack.is(Items.APPLE);
            }
        };
        storage.setItem(0, new ItemStack(Items.DIRT, 40));
        var menu = ChestMenu.threeRows(1, player.getInventory(), storage);
        player.containerMenu = menu;
        try {
            require(helper, InventoryProfilesSort.begin(player, menu), "Expected an external sort plan");
            List<Integer> indices = new ArrayList<>(List.of(0, 1, 2));
            InventoryProfilesSort.filterStorage(indices);
            require(helper, indices.equals(List.of(0, 2)), "Filtered destination must stay outside the plan");
            require(helper, InventoryProfilesSort.select(indices).equals(indices) && InventoryProfilesSort.limit(64) == 50,
                "Storage sorting must use 50 despite the worn Netherite backpack");
            require(helper, InventoryProfilesSort.select(List.of(27)).isEmpty() && !InventoryProfilesSort.canExecute(),
                "A batch cannot use a second storage capacity");
        } finally {
            InventoryProfilesSort.end();
        }
        menu.setCarried(new ItemStack(Items.APPLE));
        require(helper, !InventoryProfilesSort.begin(player, menu), "Sorting must wait for an empty cursor");
        helper.succeed();
    }

    private static void require(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
