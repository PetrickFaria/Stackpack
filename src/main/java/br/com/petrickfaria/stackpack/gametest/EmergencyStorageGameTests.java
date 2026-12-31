package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.backpack.BackpackEquipment;
import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

public final class EmergencyStorageGameTests {
    private EmergencyStorageGameTests() {}

    public static void goldRemovalAndReequip(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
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

        ItemStack loaded = GameTestSupport.loadStack(helper, GameTestSupport.saveStack(helper, removed));
        equipment.setItem(0, loaded);
        require(helper, sum(inventory) == 225 && EmergencyStorage.count(loaded) == 0,
            "Reequipping must restore the exact total and clear the stored items");
        require(helper, ItemStack.isSameItemSameComponents(seeds(1), inventory.getItem(0)),
            "The redistributed stack must retain its tags");
        helper.succeed();
    }

    public static void fullInventoryDirectSwap(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        Inventory inventory = player.getInventory();
        BackpackEquipment equipment = BackpackWearer.equipment(player);
        equipment.setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
        fill(inventory);
        inventory.setItem(0, seeds(250));
        player.inventoryMenu.setCarried(new ItemStack(Backpacks.DIAMOND.get()));
        player.inventoryMenu.clicked(46, 0, ClickType.PICKUP, player);

        ItemStack previous = player.inventoryMenu.getCarried();
        require(helper, inventory.getItem(0).getCount() == 150 && sum(inventory) == 150
            && EmergencyStorage.count(previous) == 100,
            "A full inventory must retain 150 seeds and store 100 in the removed backpack");
        require(helper, previous.is(Backpacks.NETHERITE.get()), "Surplus must follow the removed backpack");
        ItemStack saved = GameTestSupport.loadStack(helper, GameTestSupport.saveStack(helper, previous));
        require(helper, EmergencyStorage.count(saved) == 100 && GameTestSupport.payload(saved).getFirst().getCount() == 100,
            "The stored remainder must survive a save");
        player.inventoryMenu.setCarried(saved);
        player.inventoryMenu.clicked(46, 0, ClickType.PICKUP, player);
        require(helper, inventory.getItem(0).getCount() == 250 && sum(inventory) == 250
            && EmergencyStorage.count(equipment.getItem(0)) == 0,
            "The second swap must restore the 250-stack exactly once");

        inventory.setItem(1, ItemStack.EMPTY);
        player.inventoryMenu.clicked(46, 0, ClickType.PICKUP, player);
        require(helper, inventory.getItem(0).getCount() == 150 && inventory.getItem(1).getCount() == 100
            && sum(inventory) == 250 && EmergencyStorage.count(player.inventoryMenu.getCarried()) == 0,
            "With room, the extra 100 must move to the inventory without creating a payload");
        helper.succeed();
    }

    public static void reequippingDropsOnlyTheRemainder(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        BlockPos location = helper.absolutePos(new BlockPos(1, 1, 1));
        player.setPos(location.getX() + 0.5, location.getY(), location.getZ() + 0.5);
        ItemStack cached = backpackWithSurplus(player, 150);
        fill(player.getInventory());
        BackpackWearer.equipment(player).setItem(0, cached);
        var dropped = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(location).inflate(1.0),
            entity -> ItemStack.isSameItemSameComponents(entity.getItem(), seeds(1)));

        int total = dropped.stream().mapToInt(entity -> entity.getItem().getCount()).sum();
        require(helper, total == 140 && EmergencyStorage.count(cached) == 0, "Only the 140 unplaced seeds must drop");
        require(helper, dropped.stream().allMatch(entity -> entity.getItem().getCount() <= 64),
            "Dropped stacks must respect the item entity limit");
        dropped.forEach(ItemEntity::discard);
        helper.succeed();
    }

    public static void insertionIntoStoragePreservesRemainder(GameTestHelper helper) {
        ItemStack backpack = backpackWithSurplus(helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL), 150);
        BlockPos occupied = new BlockPos(0, 1, 1);
        helper.setBlock(occupied, Blocks.CHEST);
        Container chest = (Container) helper.getBlockEntity(occupied, net.minecraft.world.level.block.entity.BlockEntity.class);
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
        Container second = (Container) helper.getBlockEntity(empty, net.minecraft.world.level.block.entity.BlockEntity.class);
        second.setItem(0, chest.removeItem(1, 1));
        require(helper, sum(second) == 130 && EmergencyStorage.count(second.getItem(0)) == 0,
            "An empty chest must receive all remaining seeds and keep the backpack");
        helper.succeed();
    }

    public static void shiftRemovalReservesBackpackSlot(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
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

    public static void smallPayloadEmptiesIntoTrappedChest(GameTestHelper helper) {
        Container chest = container(helper, new BlockPos(1, 1, 1), Blocks.TRAPPED_CHEST);
        ItemStack backpack = backpackWithSurplus(helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL), 18);
        GameTestSupport.putMarker(backpack, "Marker", "preserve backpack metadata");
        chest.setItem(0, backpack);
        require(helper, sum(chest) == 8 && EmergencyStorage.count(backpack) == 0
            && GameTestSupport.payload(backpack).isEmpty()
            && GameTestSupport.marker(backpack, "Marker").equals("preserve backpack metadata"),
            "An empty trapped chest must take all eight seeds and clear only the payload");
        helper.succeed();
    }

    public static void fullChestKeepsEveryUnplacedItem(GameTestHelper helper) {
        Container chest = container(helper, new BlockPos(1, 1, 1), Blocks.CHEST);
        for (int slot = 1; slot < chest.getContainerSize(); slot++) {
            chest.setItem(slot, new ItemStack(Items.STONE, 50));
        }
        ItemStack backpack = backpackWithSurplus(helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL), 150);
        CompoundTag original = GameTestSupport.saveStack(helper, backpack);
        int entities = nearbyItemEntities(helper);
        chest.setItem(0, backpack);
        require(helper, sum(chest) == 0 && original.equals(GameTestSupport.saveStack(helper, backpack))
            && nearbyItemEntities(helper) == entities, "A full chest must preserve the stored payload without drops");
        helper.succeed();
    }

    public static void doubleChestPrefersCompatibleStacksInEitherHalf(GameTestHelper helper) {
        Container first = container(helper, new BlockPos(0, 1, 1), Blocks.CHEST);
        Container second = container(helper, new BlockPos(2, 1, 1), Blocks.CHEST);
        second.setItem(0, seeds(48));
        ItemStack differentlyTagged = seeds(12);
        GameTestSupport.putMarker(differentlyTagged, "Variety", "different");
        second.setItem(1, differentlyTagged);
        CompoundContainer chest = new CompoundContainer(first, second);
        ItemStack backpack = backpackWithSurplus(helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL), 18);

        chest.setItem(0, backpack);

        require(helper, second.getItem(0).getCount() == 50 && first.getItem(1).getCount() == 6,
            "A matching stack in the other half must be filled before the first empty slot");
        require(helper, second.getItem(1).getCount() == 12 && sum(chest) == 68 && EmergencyStorage.count(backpack) == 0
            && ItemStack.isSameItemSameComponents(first.getItem(1), seeds(1)),
            "An incompatible NBT stack must stay separate and all items must be conserved");
        helper.succeed();
    }

    public static void mixedLegacyPayloadEmptiesIntoEnderChest(GameTestHelper helper) {
        ItemStack moss = new ItemStack(Items.MOSS_BLOCK, 120);
        GameTestSupport.putMarker(moss, "Origin", "test");
        ItemStack backpack = backpackWithPayload(seeds(67), moss);
        Container chest = new PlayerEnderChestContainer();

        chest.setItem(0, backpack);

        int mossCount = 0;
        for (int slot = 1; slot < chest.getContainerSize(); slot++) {
            ItemStack inserted = chest.getItem(slot);
            require(helper, inserted.getCount() <= 50, "All deposited stacks must honor the 50-item limit");
            if (inserted.is(Items.MOSS_BLOCK)) {
                require(helper, ItemStack.isSameItemSameComponents(inserted, moss), "Moss must retain its tag");
                mossCount += inserted.getCount();
            }
        }
        require(helper, sum(chest) == 67 && mossCount == 120 && EmergencyStorage.count(backpack) == 0,
            "Both item types must be transferred exactly once into the Ender chest");
        helper.succeed();
    }

    public static void specializedStorageKeepsRejectedPayload(GameTestHelper helper) {
        ItemStack backpack = backpackWithPayload(new ItemStack(Items.SHULKER_BOX), seeds(5));
        Container shulker = container(helper, new BlockPos(1, 1, 1), Blocks.SHULKER_BOX);
        shulker.setItem(0, backpack);
        require(helper, sum(shulker) == 5 && EmergencyStorage.count(backpack) == 1,
            "Shulker boxes must accept the seeds and keep a rejected nested shulker box in the backpack");
        Container furnace = container(helper, new BlockPos(2, 1, 1), Blocks.FURNACE);
        furnace.setItem(0, shulker.removeItem(0, 1));
        require(helper, furnace.getItem(1).isEmpty() && furnace.getItem(2).isEmpty()
            && EmergencyStorage.count(furnace.getItem(0)) == 1,
            "A specialized furnace must preserve the payload without inserting it into fuel or output");
        helper.succeed();
    }

    static ItemStack backpackWithPayload(ItemStack... contents) {
        ItemStack backpack = new ItemStack(Backpacks.NETHERITE.get());
        GameTestSupport.setPayload(backpack, contents);
        return backpack;
    }

    private static Container container(GameTestHelper helper, BlockPos position, Block block) {
        helper.setBlock(position, block);
        return (Container) helper.getBlockEntity(position, net.minecraft.world.level.block.entity.BlockEntity.class);
    }

    private static int nearbyItemEntities(GameTestHelper helper) {
        var testArea = new AABB(helper.absolutePos(new BlockPos(1, 1, 1))).inflate(2);
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, testArea).size();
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
        GameTestSupport.putMarker(stack, "Variety", "test");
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
