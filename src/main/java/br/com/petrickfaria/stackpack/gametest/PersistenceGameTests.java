package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackEquipment;
import br.com.petrickfaria.stackpack.backpack.BackpackPlayerEvents;
import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraftforge.gametest.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestNamespace;
import net.minecraftforge.gametest.GameTestDontPrefix;

import java.util.ArrayList;
import java.util.UUID;

@GameTestNamespace(Stackpack.ID)
@GameTestDontPrefix
public final class PersistenceGameTests {
    private PersistenceGameTests() {}

    @GameTest(structure = "empty")
    public static void legacyPlayerRemainderSurvivesSave(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        fill(player.getInventory());
        player.getInventory().setItem(0, new ItemStack(Items.STONE, 64));

        EmergencyStorage.recoverLegacy(player, true);
        require(helper, player.getInventory().getItem(0).getCount() == 10,
            "A legacy player slot must be normalized to 10");
        Player loaded = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        GameTestSupport.copyPlayerData(player, loaded);
        for (int slot = 1; slot < 7; slot++) {
            loaded.getInventory().setItem(slot, ItemStack.EMPTY);
        }
        EmergencyStorage.recoverLegacy(loaded, false);
        require(helper, total(loaded.getInventory()) == 64, "Pending migration must survive a player save");
        EmergencyStorage.recoverLegacy(loaded, false);
        require(helper, total(loaded.getInventory()) == 64, "Recovered items must be granted only once");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void fullLegacyChestRetainsItsExcessUntilSpaceExists(GameTestHelper helper) {
        BlockPos position = new BlockPos(1, 1, 1);
        helper.setBlock(position, Blocks.CHEST);
        Container chest = (Container) helper.getBlockEntity(position, net.minecraft.world.level.block.entity.BlockEntity.class);
        chest.setItem(0, new ItemStack(Items.STONE, 50));
        chest.getItem(0).setCount(64);
        for (int slot = 1; slot < chest.getContainerSize(); slot++) {
            chest.setItem(slot, new ItemStack(Items.IRON_SWORD));
        }

        EmergencyStorage.normalizeLegacyContainer(chest);
        require(helper, chest.getItem(0).getCount() == 64, "A completely full chest must retain the legacy surplus");
        chest.removeItemNoUpdate(1);
        EmergencyStorage.normalizeLegacyContainer(chest);
        require(helper, chest.getItem(0).getCount() == 50 && chest.getItem(1).getCount() == 14,
            "A reopened chest must redistribute the surplus when room becomes available");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void deathDropsBackpackAndInventoryExactlyOnce(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        GameRules rules = level.getGameRules();
        boolean previous = rules.get(GameRules.KEEP_INVENTORY);
        rules.set(GameRules.KEEP_INVENTORY, false, level.getServer());
        try {
            DeathTestPlayer player = new DeathTestPlayer(level);
            player.snapTo(helper.absolutePos(new BlockPos(1, 1, 1)), 0, 0);
            BackpackEquipment equipment = BackpackWearer.equipment(player);
            equipment.setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
            player.getInventory().setItem(0, new ItemStack(Items.STONE, 150));
            ArrayList<ItemEntity> drops = new ArrayList<>();
            player.captureDrops(drops);

            player.dropInventory();
            require(helper, equipment.isEmpty() && player.getInventory().isEmpty(),
                "Death must clear the equipment and inventory after dropping them");
            var worldDrops = level.getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(new BlockPos(1, 1, 1))).inflate(1));
            require(helper, worldDrops.size() == 1 && drops.size() == 1,
                "The inventory drops directly and Forge captures the backpack once");
            drops.addAll(worldDrops);
            require(helper, drops.stream().map(ItemEntity::getItem).anyMatch(stack ->
                stack.is(Items.STONE) && stack.getCount() == 150), "The dropped large stack must retain all 150 items");
            require(helper, drops.stream().map(ItemEntity::getItem).anyMatch(stack ->
                stack.is(Backpacks.NETHERITE.get()) && stack.getCount() == 1), "Exactly one backpack must drop");

            player.dropInventory();
            require(helper, drops.size() == 2 && level.getEntitiesOfClass(ItemEntity.class,
                new AABB(helper.absolutePos(new BlockPos(1, 1, 1))).inflate(1)).size() == 1,
                "A second drop pass must not duplicate items");
        } finally {
            rules.set(GameRules.KEEP_INVENTORY, previous, level.getServer());
        }
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void keepInventoryRetainsEquippedBackpackOnClone(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        GameRules rules = level.getGameRules();
        boolean previous = rules.get(GameRules.KEEP_INVENTORY);
        rules.set(GameRules.KEEP_INVENTORY, true, level.getServer());
        try {
            DeathTestPlayer oldPlayer = new DeathTestPlayer(level);
            BackpackWearer.equipment(oldPlayer).setItem(0, new ItemStack(Backpacks.DIAMOND.get()));
            oldPlayer.getInventory().setItem(0, new ItemStack(Items.STONE, 125));
            ArrayList<ItemEntity> drops = new ArrayList<>();
            oldPlayer.captureDrops(drops);
            oldPlayer.dropInventory();
            require(helper, drops.isEmpty() && oldPlayer.getInventory().getItem(0).getCount() == 125,
                "keepInventory must prevent all test drops");
            DeathTestPlayer clone = new DeathTestPlayer(level);
            BackpackPlayerEvents.clonePlayer(new PlayerEvent.Clone(clone, oldPlayer, true));
            require(helper, BackpackWearer.equipment(clone).getItem(0).is(Backpacks.DIAMOND.get())
                && clone.getInventory().getMaxStackSize() == 125, "The restored player must retain the equipped tier");
        } finally {
            rules.set(GameRules.KEEP_INVENTORY, previous, level.getServer());
        }
        helper.succeed();
    }

    private static void fill(Inventory inventory) {
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            inventory.setItem(slot, new ItemStack(Items.IRON_SWORD));
        }
        inventory.setItem(Inventory.SLOT_OFFHAND, new ItemStack(Items.SHIELD));
    }

    private static int total(Container inventory) {
        int total = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(Items.STONE)) {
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

    private static final class DeathTestPlayer extends TestPlayer {
        private DeathTestPlayer(ServerLevel level) {
            super(level, new GameProfile(UUID.randomUUID(), "StackpackTest"));
        }

        private void dropInventory() {
            dropEquipment(level());
        }
    }
}
