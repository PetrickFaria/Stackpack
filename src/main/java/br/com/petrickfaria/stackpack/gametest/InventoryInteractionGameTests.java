package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import net.minecraft.core.BlockPos;
import net.minecraftforge.gametest.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestNamespace;
import net.minecraftforge.gametest.GameTestDontPrefix;
import net.minecraftforge.items.wrapper.InvWrapper;

@GameTestNamespace(Stackpack.ID)
@GameTestDontPrefix
public final class InventoryInteractionGameTests {
    private InventoryInteractionGameTests() {}

    @GameTest(structure = "empty")
    public static void dragUsesChestCapacity(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ChestMenu menu = ChestMenu.threeRows(0, player.getInventory());
        menu.setCarried(new ItemStack(Items.ENDER_PEARL, 150));
        menu.clicked(-999, AbstractContainerMenu.getQuickcraftMask(0, 0), ContainerInput.QUICK_CRAFT, player);
        for (int slot = 0; slot < 3; slot++) {
            menu.clicked(slot, AbstractContainerMenu.getQuickcraftMask(1, 0), ContainerInput.QUICK_CRAFT, player);
        }
        menu.clicked(-999, AbstractContainerMenu.getQuickcraftMask(2, 0), ContainerInput.QUICK_CRAFT, player);

        for (int slot = 0; slot < 3; slot++) {
            require(helper, menu.getSlot(slot).getItem().getCount() == 50, "Each chest slot must receive 50 pearls");
        }
        require(helper, menu.getCarried().isEmpty(), "Drag must consume exactly the 150 carried pearls");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void doubleClickUsesWearerCapacity(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        BackpackWearer.equipment(player).setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
        ChestMenu menu = ChestMenu.threeRows(0, player.getInventory());
        menu.setCarried(new ItemStack(Items.ENDER_PEARL, 100));
        menu.getSlot(1).set(new ItemStack(Items.ENDER_PEARL, 50));
        menu.getSlot(2).set(new ItemStack(Items.ENDER_PEARL, 20));
        menu.clicked(0, 0, ContainerInput.PICKUP_ALL, player);

        int remainder = menu.getSlot(1).getItem().getCount() + menu.getSlot(2).getItem().getCount();
        require(helper, menu.getCarried().getCount() == 150 && remainder == 20,
            "Double-click must consolidate 150 and conserve 20 in the chest");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void overfullSlotDoesNotMoveItemsOutOnInsert(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ChestMenu menu = ChestMenu.threeRows(0, player.getInventory());
        ItemStack incumbent = new ItemStack(Items.ENDER_PEARL, 50);
        menu.getSlot(0).set(incumbent);
        incumbent.setCount(55);
        ItemStack incoming = new ItemStack(Items.ENDER_PEARL, 3);
        ItemStack remainder = menu.getSlot(0).safeInsert(incoming);
        require(helper, incumbent.getCount() == 55 && remainder.getCount() == 3,
            "Refusing an insertion into a legacy overfull slot must preserve both stacks");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void automationWrapperConservesPearls(GameTestHelper helper) {
        BlockPos position = new BlockPos(1, 1, 1);
        helper.setBlock(position, Blocks.CHEST);
        Container chest = (Container) helper.getBlockEntity(position, net.minecraft.world.level.block.entity.BlockEntity.class);
        chest.setItem(0, new ItemStack(Items.ENDER_PEARL, 16));
        InvWrapper wrapper = new InvWrapper(chest);

        ItemStack original = new ItemStack(Items.ENDER_PEARL, 150);
        ItemStack simulated = wrapper.insertItem(0, original, true);
        require(helper, chest.getItem(0).getCount() == 16 && original.getCount() == 150
            && simulated.getCount() == 116, "Simulated insertion must preserve source and destination");
        ItemStack remaining = wrapper.insertItem(0, original, false);
        require(helper, chest.getItem(0).getCount() == 50 && remaining.getCount() == 116,
            "The wrapper must merge to 50 and return the exact remainder");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void hopperTickTransfersBeyondVanillaSixteen(GameTestHelper helper) {
        BlockPos hopperPosition = new BlockPos(1, 1, 1);
        BlockPos chestPosition = hopperPosition.above();
        helper.setBlock(hopperPosition, Blocks.HOPPER);
        helper.setBlock(chestPosition, Blocks.CHEST);
        Container hopper = (Container) helper.getBlockEntity(hopperPosition, net.minecraft.world.level.block.entity.BlockEntity.class);
        Container chest = (Container) helper.getBlockEntity(chestPosition, net.minecraft.world.level.block.entity.BlockEntity.class);
        hopper.setItem(0, new ItemStack(Items.ENDER_PEARL, 16));
        for (int slot = 1; slot < hopper.getContainerSize(); slot++) {
            hopper.setItem(slot, new ItemStack(Items.STONE, 50));
        }
        chest.setItem(0, new ItemStack(Items.ENDER_PEARL, 8));

        helper.runAtTickTime(20, () -> {
            int inHopper = hopper.getItem(0).getCount();
            int inChest = chest.getItem(0).getCount();
            require(helper, inHopper > 16 && inHopper + inChest == 24,
                "Tick-driven hopper extraction must move pearls above 16 without changing the total");
            helper.succeed();
        });
    }

    @GameTest(structure = "empty")
    public static void hotbarAndOffhandSwapConserveExcess(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ChestMenu menu = ChestMenu.threeRows(0, player.getInventory());
        menu.getSlot(0).set(new ItemStack(Items.ENDER_PEARL, 50));

        menu.clicked(0, 2, ContainerInput.SWAP, player);
        require(helper, player.getInventory().getItem(2).getCount() == 10
            && menu.getSlot(0).getItem().getCount() == 40, "Numeric swap must retain 40 in the chest");
        menu.clicked(0, Inventory.SLOT_OFFHAND, ContainerInput.SWAP, player);
        require(helper, player.getOffhandItem().getCount() == 10 && menu.getSlot(0).getItem().getCount() == 30,
            "Offhand swap must keep its own limit and conserve the remainder");
        player.getInventory().setItem(3, new ItemStack(Items.IRON_SWORD));
        menu.clicked(0, 3, ContainerInput.SWAP, player);
        require(helper, player.getInventory().getItem(3).is(Items.IRON_SWORD)
            && menu.getSlot(0).getItem().getCount() == 30, "An unsafe swap must keep both incompatible stacks");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void rightClickSplitsAndLeftClickPreservesRemainder(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ChestMenu menu = ChestMenu.threeRows(0, player.getInventory());
        menu.getSlot(0).set(new ItemStack(Items.ENDER_PEARL, 50));
        menu.clicked(0, 1, ContainerInput.PICKUP, player);
        require(helper, menu.getCarried().getCount() == 25 && menu.getSlot(0).getItem().getCount() == 25,
            "Right click must split the chest stack evenly");

        int firstInventorySlot = 27;
        menu.clicked(firstInventorySlot, 0, ContainerInput.PICKUP, player);
        require(helper, menu.getSlot(firstInventorySlot).getItem().getCount() == 10
            && menu.getCarried().getCount() == 15, "Left click must fill only the available room");
        helper.succeed();
    }

    private static void require(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
