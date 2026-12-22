package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import br.com.petrickfaria.stackpack.sort.InventoryOrdering;
import br.com.petrickfaria.stackpack.sort.SortNetwork;
import br.com.petrickfaria.stackpack.sort.SortSlots;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraftforge.gametest.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestNamespace;
import net.minecraftforge.gametest.GameTestDontPrefix;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

import java.util.List;
import java.util.UUID;

@GameTestNamespace(Stackpack.ID)
@GameTestDontPrefix
public final class InventorySortGameTests {
    private InventorySortGameTests() {}

    @GameTest(structure = "empty")
    public static void allShiftCountsUseFiftyAndKeepRemainder(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        BackpackWearer.equipment(player).restore(new ItemStack(Backpacks.NETHERITE.get()));
        var storage = new SimpleContainer(27);
        var menu = ChestMenu.threeRows(1, player.getInventory(), storage);
        for (int count : List.of(64, 75, 100, 125, 128, 150)) {
            storage.clearContent();
            player.getInventory().setItem(9, new ItemStack(Items.DIRT, count));
            menu.clicked(27, 0, ContainerInput.QUICK_MOVE, player);
            for (int index = 0; index < 3; index++) {
                check(helper, storage.getItem(index).getCount() == Math.max(0, Math.min(50, count - index * 50)),
                    "Transfer must split " + count + " dirt at slot " + index);
            }
            check(helper, player.getInventory().getItem(9).isEmpty(), "The chest had space for the whole stack");
        }
        storage.clearContent();
        for (int index = 1; index < storage.getContainerSize(); index++) {
            storage.setItem(index, new ItemStack(Items.STONE, 50));
        }
        player.getInventory().setItem(9, new ItemStack(Items.DIRT, 150));
        menu.clicked(27, 0, ContainerInput.QUICK_MOVE, player);
        check(helper, storage.getItem(0).getCount() == 50 && player.getInventory().getItem(9).getCount() == 100,
            "The remainder must stay in its original slot");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void shiftFromStorageUsesBackpackAndFuelFilters(GameTestHelper helper) {
        var tiers = List.of(ItemStack.EMPTY, new ItemStack(Backpacks.LEATHER.get()), new ItemStack(Backpacks.IRON.get()),
            new ItemStack(Backpacks.GOLD.get()), new ItemStack(Backpacks.EMERALD.get()),
            new ItemStack(Backpacks.DIAMOND.get()), new ItemStack(Backpacks.NETHERITE.get()));
        int[] expectedStacks = {5, 2, 1, 1, 1, 1, 1};
        for (int tier = 0; tier < tiers.size(); tier++) {
            Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
            BackpackWearer.equipment(player).restore(tiers.get(tier));
            var storage = new SimpleContainer(27);
            var menu = ChestMenu.threeRows(1, player.getInventory(), storage);
            storage.setItem(0, new ItemStack(Items.DIRT, 50));
            menu.clicked(0, 0, ContainerInput.QUICK_MOVE, player);
            int stackCount = 0;
            int total = 0;
            for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
                ItemStack stack = player.getInventory().getItem(i);
                if (stack.is(Items.DIRT)) {
                    stackCount++;
                    total += stack.getCount();
                    check(helper, stack.getCount() <= player.getInventory().getMaxStackSize(), "Player capacity exceeded");
                }
            }
            check(helper, stackCount == expectedStacks[tier] && total == 50 && storage.getItem(0).isEmpty(),
                "The chest must distribute exactly 50 items across the player's slots");
        }

        BlockPos pos = new BlockPos(1, 1, 1);
        for (var block : List.of(Blocks.FURNACE, Blocks.BLAST_FURNACE, Blocks.SMOKER)) {
            helper.setBlock(pos, block);
            var entity = helper.getBlockEntity(pos, net.minecraft.world.level.block.entity.BlockEntity.class);
            Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
            BackpackWearer.equipment(player).restore(new ItemStack(Backpacks.DIAMOND.get()));
            var menu = ((MenuProvider) entity).createMenu(1, player.getInventory(), player);
            player.getInventory().setItem(9, new ItemStack(Items.COAL, 125));
            menu.clicked(3, 0, ContainerInput.QUICK_MOVE, player);
            check(helper, menu.getSlot(0).getItem().isEmpty() && menu.getSlot(1).getItem().is(Items.COAL)
                && menu.getSlot(1).getItem().getCount() == 50 && menu.getSlot(2).getItem().isEmpty()
                && player.getInventory().getItem(9).getCount() == 75, "Only the fuel slot accepts coal");
        }
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void sortsPlayerAtEveryCapacityAndKeepsEquipment(GameTestHelper helper) {
        var tiers = List.of(ItemStack.EMPTY, new ItemStack(Backpacks.LEATHER.get()), new ItemStack(Backpacks.IRON.get()),
            new ItemStack(Backpacks.GOLD.get()), new ItemStack(Backpacks.EMERALD.get()),
            new ItemStack(Backpacks.DIAMOND.get()), new ItemStack(Backpacks.NETHERITE.get()));
        int[] limits = {10, 25, 50, 75, 100, 125, 150};
        for (int tier = 0; tier < limits.length; tier++) {
            Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
            ItemStack equipped = tiers.get(tier);
            if (!equipped.isEmpty()) {
                addEmergencyPayload(equipped);
            }
            BackpackWearer.equipment(player).restore(equipped);
            Inventory inventory = player.getInventory();
            inventory.setItem(0, new ItemStack(Items.COMPASS));
            inventory.setItem(39, new ItemStack(Items.IRON_HELMET));
            inventory.setItem(40, new ItemStack(Items.SHIELD));
            inventory.setItem(9, new ItemStack(Items.PAPER, 5));
            inventory.setItem(16, new ItemStack(Items.DIRT, limits[tier] - 1));
            inventory.setItem(35, new ItemStack(Items.DIRT, 1));
            check(helper, InventoryOrdering.sort(player, player.inventoryMenu, false, 0), "Player sort must succeed");
            check(helper, inventory.getItem(9).is(Items.DIRT) && inventory.getItem(9).getCount() == limits[tier]
                && inventory.getItem(10).is(Items.PAPER) && inventory.getItem(10).getCount() == 5
                && inventory.getItem(35).isEmpty(), "The first stacks must follow registry IDs and the player's capacity");
            check(helper, inventory.getItem(0).is(Items.COMPASS) && inventory.getItem(39).is(Items.IRON_HELMET)
                && inventory.getItem(40).is(Items.SHIELD) && BackpackWearer.equipment(player).getItem(0) == equipped
                && EmergencyStorage.count(equipped) == (tier == 0 ? 0 : 123), "Equipment and hotbar must remain untouched");
        }
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void sortsHotbarOnlyWhenRequestedAndHonorsLocks(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        Inventory inventory = player.getInventory();
        inventory.setItem(0, new ItemStack(Items.DIRT, 4));
        inventory.setItem(1, new ItemStack(Items.DIAMOND_SWORD));
        inventory.setItem(20, new ItemStack(Items.DIRT, 6));
        inventory.setItem(9, new ItemStack(Items.COMPASS));
        check(helper, InventoryOrdering.sort(player, player.inventoryMenu, true, (1L << 1) | (1L << 9)),
            "Player requested hotbar sorting");
        check(helper, inventory.getItem(10).is(Items.DIRT) && inventory.getItem(10).getCount() == 10
            && inventory.getItem(0).isEmpty() && inventory.getItem(1).is(Items.DIAMOND_SWORD)
            && inventory.getItem(9).is(Items.COMPASS), "Only unlocked hotbar and main slots may move");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void ordersDifferentDataStablyAndKeepsOtherInventory(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var storage = new SimpleContainer(27);
        var menu = ChestMenu.threeRows(1, player.getInventory(), storage);
        player.containerMenu = menu;
        ItemStack foreign = new ItemStack(Backpacks.LEATHER.get());
        ItemStack first = new ItemStack(Items.DIRT, 35);
        first.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Z"));
        ItemStack second = new ItemStack(Items.DIRT, 25);
        second.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("A"));
        var tool = new ItemStack(Items.IRON_PICKAXE);
        tool.setDamageValue(91);
        tool.enchant(helper.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getOrThrow(net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY), 2);
        tool.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Zulu"));
        storage.setItem(4, new ItemStack(Items.PAPER, 5));
        storage.setItem(6, first.copy());
        storage.setItem(7, second.copy());
        var matching = first.copy();
        matching.setCount(25);
        storage.setItem(9, matching);
        storage.setItem(11, tool.copy());
        storage.setItem(22, foreign.copy());
        player.getInventory().setItem(9, new ItemStack(Items.DIRT, 8));

        check(helper, InventoryOrdering.sort(player, menu, false, 0), "Chest sort must succeed");
        check(helper, storage.getItem(0).getCount() == 50 && storage.getItem(1).getCount() == 10
            && ItemStack.isSameItemSameComponents(storage.getItem(0), first)
            && ItemStack.isSameItemSameComponents(storage.getItem(1), first) && ItemStack.matches(storage.getItem(2), second),
            "Together only when the NBT matches, and full stacks first");
        check(helper, ItemStack.matches(storage.getItem(3), tool) && storage.getItem(4).is(Items.PAPER)
            && ItemStack.matches(storage.getItem(5), foreign) && storage.getItem(6).isEmpty()
            && player.getInventory().getItem(9).getCount() == 8, "Full IDs determine order, with untouched player slots");

        var saved = new ListTag();
        for (int i = 0; i < storage.getContainerSize(); i++) {
            if (!storage.getItem(i).isEmpty()) {
                var tag = GameTestSupport.saveStack(helper, storage.getItem(i));
                tag.putInt("Slot", i);
                saved.add(tag);
            }
        }
        for (int i = 0; i < saved.size(); i++) {
            var tag = saved.getCompoundOrEmpty(i);
            check(helper, ItemStack.matches(storage.getItem(tag.getIntOr("Slot", -1)), GameTestSupport.loadStack(helper, tag)),
                "NBT round-trip must preserve the organized contents");
        }
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void safelyAbortsWhenFullAndIgnoresInvalidMenus(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var storage = new SimpleContainer(27);
        var menu = ChestMenu.threeRows(1, player.getInventory(), storage);
        player.containerMenu = menu;
        for (int index = 0; index < 27; index++) {
            storage.setItem(index, new ItemStack(Items.STONE, 50));
        }
        storage.setItem(12, new ItemStack(Items.DIRT, 50));
        storage.getItem(12).setCount(64);
        check(helper, !InventoryOrdering.sort(player, menu, false, 0) && storage.getItem(12).getCount() == 64
            && storage.getItem(11).getCount() == 50, "An oversized legacy stack must remain if the replan cannot fit");
        storage.clearContent();
        check(helper, InventoryOrdering.sort(player, menu, false, 0) && storage.isEmpty(), "An empty chest is a no-op");
        menu.setCarried(new ItemStack(Items.STONE));
        check(helper, !InventoryOrdering.sort(player, menu, false, 0), "A nonempty cursor cannot trigger sorting");
        player.containerMenu = player.inventoryMenu;
        check(helper, !InventoryOrdering.sort(player, menu, false, 0), "A closed menu cannot trigger sorting");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void realStorageMenusSortAndMachineMenusStayExcluded(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.snapTo(helper.absolutePos(pos), 0, 0);
        for (var block : List.of(Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.BARREL, Blocks.SHULKER_BOX,
            Blocks.FURNACE, Blocks.BLAST_FURNACE, Blocks.SMOKER, Blocks.HOPPER, Blocks.DISPENSER, Blocks.DROPPER)) {
            helper.setBlock(pos, block);
            var entity = helper.getBlockEntity(pos, net.minecraft.world.level.block.entity.BlockEntity.class);
            var menu = ((MenuProvider) entity).createMenu(1, player.getInventory(), player);
            boolean storage = block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST
                || block == Blocks.BARREL || block == Blocks.SHULKER_BOX;
            check(helper, SortSlots.select(menu, player, false, 0).isEmpty() != storage,
                "Only general storage is eligible: " + block);
            if (storage) {
                player.containerMenu = menu;
                Container box = (Container) entity;
                box.setItem(1, new ItemStack(Items.PAPER));
                box.setItem(10, new ItemStack(Items.DIRT, 35));
                box.setItem(11, new ItemStack(Items.DIRT, 25));
                check(helper, InventoryOrdering.sort(player, menu, false, 0)
                    && box.getItem(0).is(Items.DIRT) && box.getItem(0).getCount() == 50
                    && box.getItem(1).getCount() == 10 && box.getItem(2).is(Items.PAPER), "Sorting must use fifty");
            }
        }
        var ender = player.getEnderChestInventory();
        var enderMenu = ChestMenu.threeRows(2, player.getInventory(), ender);
        player.containerMenu = enderMenu;
        ender.setItem(26, new ItemStack(Items.APPLE));
        check(helper, InventoryOrdering.sort(player, enderMenu, false, 0)
            && ender.getItem(0).is(Items.APPLE), "The Ender Chest uses its own storage");
        var doubleStorage = new SimpleContainer(54);
        var doubleMenu = ChestMenu.sixRows(3, player.getInventory(), doubleStorage);
        player.containerMenu = doubleMenu;
        doubleStorage.setItem(51, new ItemStack(Items.APPLE));
        check(helper, InventoryOrdering.sort(player, doubleMenu, false, 0)
            && doubleStorage.getItem(0).is(Items.APPLE), "A double chest is one sortable grid");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void physicalForgeGridSortsWhenLayoutIsDeferred(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var handler = new ItemStackHandler(24) {};
        handler.setStackInSlot(7, new ItemStack(Items.DIRT, 35));
        handler.setStackInSlot(15, new ItemStack(Items.DIRT, 25));
        handler.setStackInSlot(22, new ItemStack(Items.PAPER, 5));
        handler.setStackInSlot(11, new ItemStack(Items.STONE, 3));
        player.getInventory().setItem(9, new ItemStack(Items.APPLE, 4));

        var serverMenu = new ForgeGridMenu(handler, true, false);
        var screenMenu = new ForgeGridMenu(handler, false, false);
        check(helper, SortSlots.topRight(player.inventoryMenu, player).getSlotIndex() == 17,
            "The personal button uses the ninth main slot");
        check(helper, SortSlots.topRight(serverMenu, player) == null && SortSlots.topRight(screenMenu, player).getSlotIndex() == 11,
            "The physical grid anchors the button on the actual 12th column, even when that slot is protected");
        player.containerMenu = serverMenu;
        check(helper, InventoryOrdering.sort(player, serverMenu, false, 0), "A physical grid can sort before positions are assigned");
        check(helper, handler.getStackInSlot(0).is(Items.DIRT) && handler.getStackInSlot(0).getCount() == 50
            && handler.getStackInSlot(1).getCount() == 10 && handler.getStackInSlot(2).is(Items.PAPER)
            && handler.getStackInSlot(2).getCount() == 5 && handler.getStackInSlot(11).is(Items.STONE)
            && handler.getStackInSlot(11).getCount() == 3 && player.getInventory().getItem(9).is(Items.APPLE)
            && player.getInventory().getItem(9).getCount() == 4, "Raw counts, the locked slot and the player inventory are conserved");
        check(helper, SortSlots.select(new ForgeGridMenu(handler, false, true), player, false, 0).isEmpty(),
            "A virtual slot sharing the backing makes the grid ambiguous");
        helper.succeed();
    }

    private static final class ForgeGridMenu extends AbstractContainerMenu {
        ForgeGridMenu(ItemStackHandler handler, boolean undisplayed, boolean virtual) {
            super(null, 1);
            for (int i = 0; i < handler.getSlots(); i++) {
                int x = undisplayed ? 0 : (i % 12) * 18 + 8;
                int y = undisplayed ? 0 : (i / 12) * 18 + 20;
                int index = i;
                if (virtual && i == 0) {
                    addSlot(new SlotItemHandler(handler, i, x, y) {
                        @Override public ItemStack getItem() { return new ItemStack(Items.BARRIER); }
                    });
                } else {
                    addSlot(new SlotItemHandler(handler, i, x, y) {
                        @Override public boolean mayPickup(Player player) { return index != 11; }
                    });
                }
            }
        }

        @Override public boolean stillValid(Player player) { return true; }
        @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
    }

    @GameTest(structure = "empty")
    public static void validatesCurrentMenuAndSerializesTwoPlayersAndAutomation(GameTestHelper helper) {
        var a = new TestPlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "SortOne"));
        var b = new TestPlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "SortTwo"));
        var chest = new SimpleContainer(27);
        var first = ChestMenu.threeRows(3, a.getInventory(), chest);
        var second = ChestMenu.threeRows(7, b.getInventory(), chest);
        a.containerMenu = first;
        b.containerMenu = second;
        chest.setItem(7, new ItemStack(Items.DIRT, 35));
        chest.setItem(8, new ItemStack(Items.DIRT, 25));
        check(helper, !SortNetwork.trySort(a, 12, first.getStateId(), false, 0)
            && !SortNetwork.trySort(a, 3, first.getStateId() + 1, false, 0), "Wrong menus and stale states must fail");
        check(helper, SortNetwork.trySort(a, 3, first.getStateId(), false, 0), "First player may sort their open menu");
        check(helper, !SortNetwork.trySort(a, 3, first.getStateId(), false, 0), "Rapid duplicate requests must be throttled");
        var automation = new net.minecraftforge.items.wrapper.InvWrapper(chest);
        check(helper, automation.insertItem(1, new ItemStack(Items.DIRT, 2), false).isEmpty(), "Automation can add after commit");
        check(helper, SortNetwork.trySort(b, 7, second.getStateId(), false, 0)
            && chest.getItem(0).getCount() == StackLimits.STORAGE && chest.getItem(1).getCount() == 12,
            "The next player must plan from the current contents without undoing the first sort or automation");
        helper.succeed();
    }

    private static void addEmergencyPayload(ItemStack equipped) {
        GameTestSupport.setPayload(equipped, new ItemStack(Items.IRON_INGOT, 123));
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
