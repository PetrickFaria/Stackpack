package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackEquipment;
import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.items.wrapper.InvWrapper;

@GameTestHolder(Stackpack.ID)
@PrefixGameTestTemplate(false)
public final class EmergencyStorageGameTests {
    private EmergencyStorageGameTests() {}

    @GameTest(template = "empty")
    public static void goldRemovalAndReequip(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        Inventory inventory = player.getInventory();
        BackpackEquipment equipment = BackpackWearer.equipment(player);
        equipment.setItem(0, new ItemStack(Backpacks.GOLD.get()));
        fill(inventory);
        for (int slot = 0; slot < 3; slot++) {
            inventory.setItem(slot, seeds(75));
        }
        for (int slot = 3; slot < 13; slot++) {
            inventory.setItem(slot, ItemStack.EMPTY);
        }

        ItemStack removed = equipment.removeItem(0, 1);
        require(helper, sum(inventory) == 130 && EmergencyStorage.count(removed) == 95,
            "Removing Gold must distribute 130 seeds and retain the other 95");
        require(helper, inventory.getItem(0).getCount() == 10, "Original stacks must be capped at 10");

        ItemStack loaded = ItemStack.of(removed.save(new CompoundTag()));
        equipment.setItem(0, loaded);
        require(helper, sum(inventory) == 225 && EmergencyStorage.count(loaded) == 0,
            "Reequipping must restore the exact total and clear the stored items");
        require(helper, ItemStack.isSameItemSameTags(seeds(1), inventory.getItem(0)),
            "The redistributed stack must retain its tags");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void fullInventoryDirectSwap(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        Inventory inventory = player.getInventory();
        BackpackEquipment equipment = BackpackWearer.equipment(player);
        equipment.setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
        fill(inventory);
        inventory.setItem(0, seeds(150));
        player.inventoryMenu.setCarried(new ItemStack(Backpacks.LEATHER.get()));
        player.inventoryMenu.clicked(46, 0, ClickType.PICKUP, player);

        ItemStack previous = player.inventoryMenu.getCarried();
        require(helper, sum(inventory) == 25 && EmergencyStorage.count(previous) == 125,
            "A direct swap must use the destination capacity and preserve the remainder");
        require(helper, previous.is(Backpacks.NETHERITE.get()), "Surplus must follow the removed backpack");
        player.inventoryMenu.clicked(46, 0, ClickType.PICKUP, player);
        require(helper, sum(inventory) == 150 && EmergencyStorage.count(equipment.getItem(0)) == 0,
            "The second swap must restore the 150-stack exactly once");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void reequippingDropsOnlyTheRemainder(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos location = helper.absolutePos(new BlockPos(1, 1, 1));
        player.setPos(location.getX() + 0.5, location.getY(), location.getZ() + 0.5);
        ItemStack cached = backpackWithSurplus(player, 150);
        fill(player.getInventory());
        BackpackWearer.equipment(player).setItem(0, cached);
        var dropped = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(location).inflate(1.0),
            entity -> ItemStack.isSameItemSameTags(entity.getItem(), seeds(1)));

        int total = dropped.stream().mapToInt(entity -> entity.getItem().getCount()).sum();
        require(helper, total == 140 && EmergencyStorage.count(cached) == 0, "Only the 140 unplaced seeds must drop");
        require(helper, dropped.stream().allMatch(entity -> entity.getItem().getCount() <= 64),
            "Dropped stacks must respect the item entity limit");
        dropped.forEach(ItemEntity::discard);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void insertionIntoStoragePreservesRemainder(GameTestHelper helper) {
        ItemStack backpack = backpackWithSurplus(helper.makeMockPlayer(), 150);
        BlockPos occupied = new BlockPos(0, 1, 1);
        helper.setBlock(occupied, Blocks.CHEST);
        Container chest = (Container) helper.getBlockEntity(occupied);
        chest.setItem(0, seeds(40));
        for (int slot = 2; slot < chest.getContainerSize(); slot++) {
            chest.setItem(slot, new ItemStack(Items.STONE, 50));
        }

        InvWrapper automation = new InvWrapper(chest);
        require(helper, automation.insertItem(1, backpack, true).isEmpty() && EmergencyStorage.count(backpack) == 140
            && chest.getItem(0).getCount() == 40, "Simulated insertion must not transfer emergency items");
        require(helper, automation.insertItem(1, backpack, false).isEmpty(), "Chest must receive the backpack");
        ItemStack inserted = chest.getItem(1);
        require(helper, inserted.is(Backpacks.NETHERITE.get()) && chest.getItem(0).getCount() == 50
            && EmergencyStorage.count(inserted) == 130, "Partially full chest must preserve the 130 remaining seeds");

        BlockPos empty = new BlockPos(2, 1, 1);
        helper.setBlock(empty, Blocks.CHEST);
        Container second = (Container) helper.getBlockEntity(empty);
        second.setItem(0, chest.removeItem(1, 1));
        require(helper, sum(second) == 130 && EmergencyStorage.count(second.getItem(0)) == 0,
            "An empty chest must receive all remaining seeds and keep the backpack");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void shiftRemovalReservesBackpackSlot(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        Inventory inventory = player.getInventory();
        BackpackWearer.equipment(player).setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
        fill(inventory);
        inventory.setItem(0, seeds(150));
        inventory.setItem(1, ItemStack.EMPTY);

        player.inventoryMenu.clicked(46, 0, ClickType.QUICK_MOVE, player);
        ItemStack removed = inventory.getItem(1);
        require(helper, removed.is(Backpacks.NETHERITE.get()) && sum(inventory) == 10
            && EmergencyStorage.count(removed) == 140, "Shift must reserve the backpack destination before resizing");
        helper.succeed();
    }

    private static ItemStack backpackWithSurplus(Player player, int count) {
        BackpackEquipment equipment = BackpackWearer.equipment(player);
        equipment.setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
        fill(player.getInventory());
        player.getInventory().setItem(0, seeds(count));
        return equipment.removeItem(0, 1);
    }

    private static void fill(Inventory inventory) {
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            inventory.setItem(slot, new ItemStack(Items.IRON_SWORD));
        }
        inventory.setItem(Inventory.SLOT_OFFHAND, new ItemStack(Items.SHIELD));
    }

    private static ItemStack seeds(int count) {
        ItemStack stack = new ItemStack(Items.WHEAT_SEEDS, count);
        stack.getOrCreateTag().putString("Variety", "test");
        return stack;
    }

    private static int sum(Container inventory) {
        int total = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(Items.WHEAT_SEEDS)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static void require(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
