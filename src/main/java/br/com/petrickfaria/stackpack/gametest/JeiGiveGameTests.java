package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import br.com.petrickfaria.stackpack.compat.JeiGiveRequest;
import io.netty.buffer.Unpooled;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

import java.util.List;

public final class JeiGiveGameTests {
    private JeiGiveGameTests() {}

    public static void grantsCurrentBackpackCapacity(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var inventory = player.getInventory();
        var menu = ChestMenu.threeRows(1, inventory);
        player.containerMenu = menu;
        var tiers = List.of(ItemStack.EMPTY, new ItemStack(Backpacks.LEATHER.get()), new ItemStack(Backpacks.COPPER.get()),
            new ItemStack(Backpacks.IRON.get()), new ItemStack(Backpacks.GOLD.get()), new ItemStack(Backpacks.EMERALD.get()),
            new ItemStack(Backpacks.DIAMOND.get()), new ItemStack(Backpacks.NETHERITE.get()), ItemStack.EMPTY);
        int[] capacities = {10, 25, 50, 75, 100, 125, 150, 250, 10};
        ItemStack ingredient = new ItemStack(Items.ENDER_PEARL);
        GameTestSupport.putMarker(ingredient, "test", "jei ingredient");

        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        JeiGiveRequest request;
        try {
            JeiGiveRequest.CODEC.encode(buffer, new JeiGiveRequest(menu.containerId, ingredient));
            request = JeiGiveRequest.CODEC.decode(buffer);
            helper.assertTrue(request.menuId() == menu.containerId
                && ItemStack.matches(request.ingredient(), ingredient) && !buffer.isReadable(),
                "The request must preserve the menu and exact ingredient");
            for (int i = 0; i < capacities.length; i++) {
                menu.setCarried(ItemStack.EMPTY);
                BackpackWearer.equipment(player).setItem(0, tiers.get(i));
                int given = JeiGiveRequest.give(player, request.ingredient());
                ClientboundSetCursorItemPacket.STREAM_CODEC.encode(buffer, new ClientboundSetCursorItemPacket(menu.getCarried()));
                ItemStack received = ClientboundSetCursorItemPacket.STREAM_CODEC.decode(buffer).contents();
                helper.assertTrue(given == capacities[i] && received.getCount() == given && inventory.isEmpty(),
                    "Expected one stack of " + capacities[i] + " on the cursor");
                helper.assertTrue(ItemStack.isSameItemSameComponents(received, ingredient) && ingredient.getCount() == 1
                    && !buffer.isReadable(), "The cursor packet must preserve the item's data and count");
            }
        } finally {
            buffer.release();
        }
        helper.succeed();
    }

    public static void protectsCursorAndHonorsPlacement(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        BackpackWearer.equipment(player).setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
        var inventory = player.getInventory();
        var menu = ChestMenu.threeRows(1, inventory);
        player.containerMenu = menu;
        var dirt = new ItemStack(Items.DIRT);
        for (int slot = 0; slot < inventory.getNonEquipmentItems().size(); slot++) {
            inventory.setItem(slot, new ItemStack(Items.STONE, 150));
        }
        var unrelated = dirt.copyWithCount(4);
        GameTestSupport.putMarker(unrelated, "test", "separate");
        menu.setCarried(unrelated.copy());
        helper.assertTrue(JeiGiveRequest.give(player, dirt) == 0 && ItemStack.matches(menu.getCarried(), unrelated),
            "A different stack on the cursor must survive a give request");
        menu.setCarried(dirt.copyWithCount(247));
        helper.assertTrue(JeiGiveRequest.give(player, dirt) == 3 && JeiGiveRequest.give(player, dirt) == 0
            && menu.getCarried().getCount() == 250 && inventory.getItem(0).is(Items.STONE),
            "Matching items must fill precisely the cursor capacity even with a full inventory");
        BackpackWearer.equipment(player).setItem(0, new ItemStack(Backpacks.DIAMOND.get()));
        helper.assertTrue(JeiGiveRequest.give(player, dirt) == 0 && menu.getCarried().getCount() == 250,
            "A preexisting oversized cursor stack must remain intact");
        BackpackWearer.equipment(player).setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
        menu.clicked(0, 0, ClickType.PICKUP, player);
        helper.assertTrue(menu.getSlot(0).getItem().getCount() == 50 && menu.getCarried().getCount() == 200,
            "Placing a cursor stack must respect the chest slot limit and preserve the remainder");
        inventory.setItem(9, ItemStack.EMPTY);
        menu.clicked(27, 0, ClickType.PICKUP, player);
        helper.assertTrue(inventory.getItem(9).getCount() == 200 && menu.getCarried().isEmpty(),
            "The remainder must go only to the chosen player slot");
        helper.succeed();
    }

    public static void preservesItemRestrictions(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        BackpackWearer.equipment(player).setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
        var menu = player.containerMenu;
        var sword = new ItemStack(Items.IRON_SWORD);
        sword.setDamageValue(12);
        helper.assertTrue(JeiGiveRequest.give(player, sword) == 1 && ItemStack.matches(menu.getCarried(), sword)
            && JeiGiveRequest.give(player, sword) == 0,
            "A damaged non-stackable item must be given as one");
        helper.assertTrue(JeiGiveRequest.give(player, new ItemStack(Items.STONE, 64)) == 0,
            "The request cannot carry a quantity supplied by the client");
        var backpack = new ItemStack(Backpacks.LEATHER.get());
        GameTestSupport.setPayload(backpack, new ItemStack(Items.DIAMOND, 250));
        menu.setCarried(ItemStack.EMPTY);
        helper.assertTrue(JeiGiveRequest.give(player, backpack) == 1 && GameTestSupport.payload(menu.getCarried()).isEmpty()
            && GameTestSupport.payload(backpack).getFirst().getCount() == 250,
            "A given backpack must not clone emergency items from the ingredient");
        helper.succeed();
    }
}
