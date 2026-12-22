package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackItem;
import br.com.petrickfaria.stackpack.backpack.BackpackSlot;
import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import net.minecraftforge.gametest.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestNamespace;
import net.minecraftforge.gametest.GameTestDontPrefix;

@GameTestNamespace(Stackpack.ID)
@GameTestDontPrefix
public final class BackpackEquipmentGameTests {
    private static final int BACKPACK = 46;

    private BackpackEquipmentGameTests() {}

    @GameTest(structure = "empty")
    public static void equipAndRemoveEachTier(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        InventoryMenu menu = player.inventoryMenu;
        require(helper, menu.slots.size() == 47 && menu.getSlot(BACKPACK) instanceof BackpackSlot,
            "Expected one additional dedicated equipment slot");
        require(helper, menu.getSlot(45).getContainerSlot() == 40, "Offhand must remain in its original slot");

        for (BackpackItem item : new BackpackItem[] {Backpacks.LEATHER.get(), Backpacks.IRON.get(),
            Backpacks.GOLD.get(), Backpacks.EMERALD.get(), Backpacks.DIAMOND.get(), Backpacks.NETHERITE.get()}) {
            menu.setCarried(new ItemStack(item));
            menu.clicked(BACKPACK, 0, ContainerInput.PICKUP, player);
            require(helper, menu.getCarried().isEmpty() && menu.getSlot(BACKPACK).getItem().is(item),
                "The selected backpack must move into the equipment slot");
            require(helper, player.getInventory().getMaxStackSize() == item.capacity(),
                "Equipping must update the inventory capacity");
            require(helper, menu.getSlot(45).getMaxStackSize(new ItemStack(Items.ENDER_PEARL)) == item.capacity(),
                "The offhand must use the equipped capacity");
            menu.clicked(BACKPACK, 0, ContainerInput.PICKUP, player);
            require(helper, menu.getCarried().is(item) && player.getInventory().getMaxStackSize() == 10,
                "Removing must return the same backpack and restore the default capacity");
        }
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void swapAndRejectOtherItems(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        InventoryMenu menu = player.inventoryMenu;
        menu.setCarried(new ItemStack(Items.DIAMOND_CHESTPLATE));
        menu.clicked(BACKPACK, 0, ContainerInput.PICKUP, player);
        require(helper, menu.getCarried().is(Items.DIAMOND_CHESTPLATE) && !menu.getSlot(BACKPACK).hasItem(),
            "Armor must not move into the backpack slot");

        menu.setCarried(new ItemStack(Backpacks.LEATHER.get()));
        menu.clicked(BACKPACK, 0, ContainerInput.PICKUP, player);
        menu.setCarried(new ItemStack(Backpacks.NETHERITE.get()));
        menu.clicked(BACKPACK, 0, ContainerInput.PICKUP, player);
        require(helper, menu.getCarried().is(Backpacks.LEATHER.get())
            && player.getInventory().getMaxStackSize() == 150, "Replacing with a higher tier must apply its limit");
        menu.clicked(BACKPACK, 0, ContainerInput.PICKUP, player);
        require(helper, menu.getCarried().is(Backpacks.NETHERITE.get())
            && player.getInventory().getMaxStackSize() == 25, "Replacing with a lower tier must apply its limit");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void equipmentPersistsInPlayerData(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ItemStack backpack = new ItemStack(Backpacks.NETHERITE.get());
        backpack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Persistent backpack"));
        BackpackWearer.equipment(player).setItem(0, backpack);

        Player loaded = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        GameTestSupport.copyPlayerData(player, loaded);
        require(helper, ItemStack.matches(backpack, BackpackWearer.equipment(loaded).getItem(0)),
            "Player data must preserve the equipped backpack");
        require(helper, loaded.getInventory().getMaxStackSize() == 150, "Capacity must be restored on load");
        helper.succeed();
    }

    private static void require(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
