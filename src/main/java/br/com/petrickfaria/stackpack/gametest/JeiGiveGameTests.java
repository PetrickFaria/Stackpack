package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import br.com.petrickfaria.stackpack.compat.JeiGiveRequest;
import io.netty.buffer.Unpooled;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class JeiGiveGameTests {
    private JeiGiveGameTests() {}

    public static void grantsCurrentBackpackCapacity(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var inventory = player.getInventory();
        player.containerMenu = ChestMenu.threeRows(1, inventory);
        var tiers = List.of(ItemStack.EMPTY, new ItemStack(Backpacks.LEATHER.get()), new ItemStack(Backpacks.IRON.get()),
            new ItemStack(Backpacks.GOLD.get()), new ItemStack(Backpacks.EMERALD.get()),
            new ItemStack(Backpacks.DIAMOND.get()), new ItemStack(Backpacks.NETHERITE.get()), ItemStack.EMPTY);
        int[] capacities = {10, 25, 50, 75, 100, 125, 150, 10};
        ItemStack ingredient = new ItemStack(Items.ENDER_PEARL);
        GameTestSupport.putMarker(ingredient, "test", "jei ingredient");

        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        JeiGiveRequest request;
        try {
            JeiGiveRequest.CODEC.encode(buffer, new JeiGiveRequest(ingredient));
            request = JeiGiveRequest.CODEC.decode(buffer);
            helper.assertTrue(ItemStack.matches(request.ingredient(), ingredient) && !buffer.isReadable(),
                "The request must carry only the exact ingredient");
        } finally {
            buffer.release();
        }
        for (int i = 0; i < capacities.length; i++) {
            inventory.clearContent();
            BackpackWearer.equipment(player).setItem(0, tiers.get(i));
            int given = JeiGiveRequest.give(player, request.ingredient());
            helper.assertTrue(given == capacities[i] && inventory.getItem(0).getCount() == given
                && inventory.getItem(1).isEmpty(), "Expected exactly one stack of " + capacities[i]);
            helper.assertTrue(ItemStack.isSameItemSameComponents(inventory.getItem(0), ingredient)
                && ingredient.getCount() == 1 && player.containerMenu.getCarried().isEmpty(),
                "Giving an ingredient must preserve its data and the menu cursor");
        }
        helper.succeed();
    }

    public static void preservesInventoryWhenSpaceRunsOut(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.CREATIVE);
        var inventory = player.getInventory();
        var dirt = new ItemStack(Items.DIRT);
        for (int slot = 0; slot < inventory.getNonEquipmentItems().size(); slot++) {
            inventory.setItem(slot, new ItemStack(Items.STONE, 10));
        }
        inventory.setItem(0, dirt.copyWithCount(7));
        var unrelated = dirt.copyWithCount(4);
        GameTestSupport.putMarker(unrelated, "test", "separate");
        inventory.setItem(1, unrelated);
        helper.assertTrue(JeiGiveRequest.give(player, dirt) == 3 && inventory.getItem(0).getCount() == 10,
            "Only the three units that fit must be added");
        helper.assertTrue(JeiGiveRequest.give(player, dirt) == 0 && inventory.getItem(1).getCount() == 4
            && ItemStack.isSameItemSameComponents(inventory.getItem(1), unrelated)
            && inventory.getItem(2).getCount() == 10, "A full inventory must stay intact");
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(player.blockPosition()).inflate(3)).isEmpty(),
            "Inventory overflow must not create dropped entities");
        helper.succeed();
    }

    public static void preservesItemRestrictions(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        BackpackWearer.equipment(player).setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
        var inventory = player.getInventory();
        var sword = new ItemStack(Items.IRON_SWORD);
        sword.setDamageValue(12);
        helper.assertTrue(JeiGiveRequest.give(player, sword) == 1 && ItemStack.matches(inventory.getItem(0), sword),
            "A damaged non-stackable item must be given as one");
        helper.assertTrue(JeiGiveRequest.give(player, new ItemStack(Items.STONE, 64)) == 0,
            "The request cannot carry a quantity supplied by the client");
        var backpack = new ItemStack(Backpacks.LEATHER.get());
        GameTestSupport.setPayload(backpack, new ItemStack(Items.DIAMOND, 150));
        helper.assertTrue(JeiGiveRequest.give(player, backpack) == 1 && GameTestSupport.payload(inventory.getItem(1)).isEmpty()
            && GameTestSupport.payload(backpack).getFirst().getCount() == 150,
            "A given backpack must not clone emergency items from the ingredient");
        helper.succeed();
    }
}
