package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraftforge.gametest.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.gametest.GameTestNamespace;
import net.minecraftforge.gametest.GameTestDontPrefix;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

import java.util.List;

@GameTestNamespace(Stackpack.ID)
@GameTestDontPrefix
public final class ExternalInventoryGameTests {
    private ExternalInventoryGameTests() {}

    @GameTest(structure = "empty")
    public static void vanillaStorageUsesFiftyThroughForge(GameTestHelper helper) {
        for (var block : List.of(Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.COPPER_CHEST, Blocks.WAXED_OXIDIZED_COPPER_CHEST,
            Blocks.BARREL, Blocks.SHULKER_BOX,
            Blocks.HOPPER, Blocks.DISPENSER, Blocks.DROPPER)) {
            BlockPos pos = new BlockPos(1, 1, 1);
            // Copper chest variants retain their block entity and contents when oxidized or waxed.
            helper.setBlock(pos, Blocks.AIR);
            helper.setBlock(pos, block);
            checkInsertLimit(helper, itemHandler(helper, pos, null), 0, new ItemStack(Items.ENDER_PEARL, 64), 50);
        }

        var chestCart = helper.spawn(EntityType.CHEST_MINECART, new BlockPos(1, 2, 1));
        var hopperCart = helper.spawn(EntityType.HOPPER_MINECART, new BlockPos(2, 2, 1));
        for (Container container : List.<Container>of(chestCart, hopperCart, helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL).getEnderChestInventory())) {
            checkInsertLimit(helper, new InvWrapper(container), 0, new ItemStack(Items.ENDER_PEARL, 64), 50);
        }
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void copperGolemRespectsDestinationLimit(GameTestHelper helper) throws ReflectiveOperationException {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.COPPER_CHEST);
        Container chest = (Container) helper.getBlockEntity(pos, net.minecraft.world.level.block.entity.BlockEntity.class);
        var golem = helper.spawn(EntityType.COPPER_GOLEM, new BlockPos(2, 1, 1));
        chest.setItem(0, new ItemStack(Items.ENDER_PEARL, 49));
        for (int slot = 1; slot < chest.getContainerSize(); slot++) {
            chest.setItem(slot, new ItemStack(Items.IRON_SWORD));
        }
        golem.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.ENDER_PEARL, 16));

        var deposit = TransportItemsBetweenContainers.class.getDeclaredMethod("addItemsToContainer", PathfinderMob.class, Container.class);
        deposit.setAccessible(true);
        ItemStack remainder = (ItemStack) deposit.invoke(null, golem, chest);
        require(helper, chest.getItem(0).getCount() == 50 && remainder.is(Items.ENDER_PEARL) && remainder.getCount() == 15,
            "A copper golem must fill the last unit of available space and retain the other 15 pearls");

        chest.removeItemNoUpdate(1);
        golem.setItemSlot(EquipmentSlot.MAINHAND, remainder);
        require(helper, ((ItemStack) deposit.invoke(null, golem, chest)).isEmpty() && chest.getItem(1).getCount() == 15,
            "The golem must place the exact remainder when an empty slot becomes available");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void brewingAndFurnaceCapsKeepTheirSlotRules(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.BREWING_STAND);
        IItemHandler brewing = itemHandler(helper, pos, null);
        checkInsertLimit(helper, brewing, 3, new ItemStack(Items.NETHER_WART, 64), 50);
        checkInsertLimit(helper, brewing, 4, new ItemStack(Items.BLAZE_POWDER, 64), 50);
        checkInsertLimit(helper, brewing, 0, new ItemStack(Items.GLASS_BOTTLE, 64), 1);
        require(helper, brewing.insertItem(1, new ItemStack(Items.COAL), false).getCount() == 1,
            "The potion slot must refuse coal");

        for (var block : List.of(Blocks.FURNACE, Blocks.BLAST_FURNACE, Blocks.SMOKER)) {
            helper.setBlock(pos, block);
            Container furnace = (Container) helper.getBlockEntity(pos, net.minecraft.world.level.block.entity.BlockEntity.class);
            Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
            BackpackWearer.equipment(player).setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
            var menu = ((net.minecraft.world.MenuProvider) furnace).createMenu(1, player.getInventory(), player);
            player.getInventory().setItem(9, new ItemStack(Items.COAL, 150));
            menu.clicked(3, 0, ClickType.QUICK_MOVE, player);
            require(helper, furnace.getItem(1).getCount() == 50 && player.getInventory().getItem(9).getCount() == 100,
                "Shift-click into fuel must move 50 and preserve the other 100");
            IItemHandler top = itemHandler(helper, pos, Direction.UP);
            IItemHandler bottom = itemHandler(helper, pos, Direction.DOWN);
            checkInsertLimit(helper, top, 0, new ItemStack(Items.RAW_IRON, 64), 50);
            require(helper, bottom.extractItem(1, 10, true).isEmpty(), "The bottom face must not extract coal");
            require(helper, bottom.insertItem(0, new ItemStack(Items.IRON_INGOT), true).getCount() == 1,
                "The bottom face must not accept items into the result");
            require(helper, !menu.getSlot(2).mayPlace(new ItemStack(Items.IRON_INGOT)), "Output must refuse GUI insertions");
        }
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void genericContainerRespectsFiltersAndLegacyOverfill(GameTestHelper helper) {
        SimpleContainer storage = new SimpleContainer(2) {
            @Override
            public boolean canPlaceItem(int slot, ItemStack stack) {
                return slot == 0 && stack.is(Items.ENDER_PEARL);
            }
        };
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        BackpackWearer.equipment(player).setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
        TestMenu menu = new TestMenu(player, new Slot(storage, 0, 0, 0), new Slot(storage, 1, 0, 0));
        menu.setCarried(new ItemStack(Items.ENDER_PEARL, 100));
        menu.clicked(1, 0, ClickType.PICKUP, player);
        require(helper, storage.getItem(1).isEmpty(), "Normal click must preserve the container's filter");
        menu.clicked(0, 0, ClickType.PICKUP, player);
        require(helper, storage.getItem(0).getCount() == 50 && menu.getCarried().getCount() == 50,
            "Generic slot cap must apply even with a Netherite backpack");

        storage.getItem(0).setCount(60);
        ItemStack offered = new ItemStack(Items.ENDER_PEARL, 6);
        require(helper, new InvWrapper(storage).insertItem(0, offered, false).getCount() == 6,
            "Forge must not grow the overfilled stack");
        require(helper, HopperBlockEntity.addItem(null, storage, offered, null).getCount() == 6,
            "Direct hopper insertion must not grow the overfilled stack");
        require(helper, storage.getItem(0).getCount() == 60 && storage.getItem(1).isEmpty(),
            "The original 60 items must remain available");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void genericForgeMenuAndAutomationShareLimits(GameTestHelper helper) {
        ItemStackHandler handler = new ItemStackHandler(4) {
            @Override
            public int getSlotLimit(int slot) {
                return switch (slot) {
                    case 1 -> 1;
                    case 2 -> 0;
                    case 3 -> 256;
                    default -> super.getSlotLimit(slot);
                };
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot != 0 || stack.is(Items.ENDER_PEARL);
            }
        };
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        BackpackWearer.equipment(player).setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
        TestMenu menu = new TestMenu(player, new SlotItemHandler(handler, 0, 0, 0));
        ItemStack pearls = new ItemStack(Items.ENDER_PEARL, 150);
        GameTestSupport.putMarker(pearls, "source", "fixture");
        player.getInventory().setItem(0, pearls);
        menu.clicked(1, 0, ClickType.QUICK_MOVE, player);
        require(helper, handler.getStackInSlot(0).getCount() == 50 && player.getInventory().getItem(0).getCount() == 100
            && ItemStack.isSameItemSameComponents(pearls, handler.getStackInSlot(0)),
            "Shift-click into a Forge-backed GUI must conserve tagged items and use the destination limit");
        require(helper, handler.extractItem(0, 1, false).getCount() == 1, "Automation must extract from a full slot");
        menu.setCarried(pearls.copy());
        menu.clicked(0, 0, ClickType.PICKUP, player);
        require(helper, handler.getStackInSlot(0).getCount() == 50 && menu.getCarried().getCount() == 99,
            "Normal click must merge exactly one beyond the native limit of 16");

        checkInsertLimit(helper, handler, 1, new ItemStack(Items.COBBLESTONE, 64), 1);
        checkInsertLimit(helper, handler, 2, new ItemStack(Items.DIAMOND_SWORD, 4), 0);
        checkInsertLimit(helper, handler, 3, new ItemStack(Items.COBBLESTONE, 64), 64);
        require(helper, handler.insertItem(0, new ItemStack(Items.COAL), false).getCount() == 1,
            "Automation must respect the normal slot's filter");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void standardHandlerProductionWaitsAndTransportConservesItems(GameTestHelper helper) {
        ItemStackHandler machine = new ItemStackHandler(3) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return switch (slot) {
                    case 0 -> stack.is(Items.RAW_IRON);
                    case 1 -> stack.is(Items.COAL);
                    default -> stack.is(Items.IRON_INGOT);
                };
            }
        };
        checkInsertLimit(helper, machine, 0, new ItemStack(Items.RAW_IRON, 64), 50);
        checkInsertLimit(helper, machine, 1, new ItemStack(Items.COAL, 64), 50);
        checkInsertLimit(helper, machine, 2, new ItemStack(Items.IRON_INGOT, 49), 49);
        for (int tick = 0; tick < 2; tick++) {
            ItemStack output = new ItemStack(Items.IRON_INGOT);
            if (machine.insertItem(2, output, true).isEmpty()) {
                machine.insertItem(2, output, false);
                machine.extractItem(0, 1, false);
                machine.extractItem(1, 1, false);
            }
        }
        require(helper, machine.getStackInSlot(0).getCount() == 49 && machine.getStackInSlot(1).getCount() == 49,
            "Production through the Forge insertion contract must not consume inputs when output is full");
        ItemStackHandler nextMachine = new ItemStackHandler(1);
        ItemStack output = machine.extractItem(2, 50, true);
        ItemStack remainder = nextMachine.insertItem(0, output, false);
        machine.extractItem(2, output.getCount() - remainder.getCount(), false);
        require(helper, machine.getStackInSlot(2).isEmpty() && nextMachine.getStackInSlot(0).getCount() == 50,
            "Automation must transfer the produced items exactly once");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void legacyForgeStorageRedistributesWithoutLosingTags(GameTestHelper helper) {
        ItemStackHandler storage = new ItemStackHandler(3);
        ItemStack original = new ItemStack(Items.ENDER_PEARL, 110);
        GameTestSupport.putMarker(original, "source", "legacy");
        storage.setStackInSlot(0, original.copy());
        ItemStack partial = original.copy();
        partial.setCount(45);
        storage.setStackInSlot(1, partial.copy());
        storage.setStackInSlot(2, new ItemStack(Items.STONE, 50));
        EmergencyStorage.normalizeLegacyHandler(storage);
        require(helper, storage.getStackInSlot(0).getCount() == 105 && storage.getStackInSlot(1).getCount() == 50,
            "Legacy storage must merge where possible and retain the overflow in its source");
        require(helper, storage.insertItem(0, partial, false).getCount() == 45, "Overfilled slots must refuse further arrivals");
        storage.setStackInSlot(2, ItemStack.EMPTY);
        EmergencyStorage.normalizeLegacyHandler(storage);
        require(helper, storage.getStackInSlot(0).getCount() == 55 && storage.getStackInSlot(2).getCount() == 50,
            "A free slot must take 50 without deleting the final surplus");
        ItemStackHandler reloaded = new ItemStackHandler(storage.getSlots());
        var registries = helper.getLevel().registryAccess();
        reloaded.deserializeNBT(registries, storage.serializeNBT(registries));
        for (int slot = 0; slot < storage.getSlots(); slot++) {
            require(helper, ItemStack.matches(storage.getStackInSlot(slot), reloaded.getStackInSlot(slot))
                && ItemStack.isSameItemSameComponents(original, reloaded.getStackInSlot(slot)), "Save/load must keep counts and tags");
        }
        helper.succeed();
    }

    private static IItemHandler itemHandler(GameTestHelper helper, BlockPos pos, Direction side) {
        return helper.getBlockEntity(pos, net.minecraft.world.level.block.entity.BlockEntity.class).getCapability(ForgeCapabilities.ITEM_HANDLER, side)
            .orElseThrow(() -> new IllegalStateException("Missing item capability"));
    }

    private static void checkInsertLimit(GameTestHelper helper, IItemHandler handler, int slot, ItemStack offer, int capacity) {
        ItemStack simulated = handler.insertItem(slot, offer.copy(), true);
        require(helper, simulated.getCount() == offer.getCount() - capacity && handler.getStackInSlot(slot).isEmpty(),
            "Simulation must report the available capacity and leave storage untouched at slot " + slot
                + " in " + handler.getClass().getSimpleName() + " (inserted " + (offer.getCount() - simulated.getCount())
                + ", expected " + capacity + ", existing " + handler.getStackInSlot(slot).getCount() + ")");
        ItemStack actual = handler.insertItem(slot, offer.copy(), false);
        require(helper, actual.getCount() == simulated.getCount() && handler.getStackInSlot(slot).getCount() == capacity,
            "Actual insertion must match simulation and preserve the remainder at slot " + slot);
    }

    private static void require(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }

    private static final class TestMenu extends AbstractContainerMenu {
        private final int destinationCount;

        private TestMenu(Player player, Slot... destinations) {
            super(MenuType.GENERIC_9x3, 1);
            for (Slot destination : destinations) {
                addSlot(destination);
            }
            destinationCount = destinations.length;
            addSlot(new Slot(player.getInventory(), 0, 0, 0));
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            Slot source = getSlot(index);
            ItemStack stack = source.getItem();
            ItemStack original = stack.copy();
            return moveItemStackTo(stack, 0, destinationCount, false) ? original : ItemStack.EMPTY;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }
}
