package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.sort.InventoryOrdering;
import br.com.petrickfaria.stackpack.sort.SortNetwork;
import br.com.petrickfaria.stackpack.sort.SortSlots;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = Stackpack.ID, bus = Mod.EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public final class ArcaneSortGameTests {
    private ArcaneSortGameTests() {}

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        if (ModList.get().getModContainerById("bausarcanos")
            .filter(mod -> mod.getModInfo().getVersion().toString().equals("1.0.6")).isPresent()) {
            event.register(ArcaneSortGameTests.class);
        }
    }

    @GameTest(templateNamespace = Stackpack.ID, template = "empty")
    public static void allLocalTiersSortBeyondTheViewport(GameTestHelper helper) {
        var player = player(helper, "ArcaneSorter");
        var tiers = new String[] {"vazio", "base", "ferro", "ouro", "esmeralda", "diamante", "netherita"};
        for (int tier = 0; tier < tiers.length; tier++) {
            BlockEntity chest = place(helper, tiers[tier], 1);
            AbstractContainerMenu menu = open(player, chest);
            var handler = (InvWrapper) chest.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElseThrow();
            var contents = handler.getInv();
            int capacity = handler.getSlots();
            require(helper, capacity == (tier * 2 + 1 + (tier == 6 ? 2 : 0)) * 9, tiers[tier]);
            for (int i = 0; i < capacity; i++) {
                contents.setItem(i, new ItemStack(Items.STONE, 50));
            }
            player.getInventory().setItem(9, new ItemStack(Items.STICK, 3));
            contents.setItem(capacity - 1, new ItemStack(Items.APPLE, 50));
            contents.setItem(capacity - 2, new ItemStack(Items.DIRT, 20));
            contents.setItem(capacity - 3, new ItemStack(Items.DIRT, 40));
            var tool = new ItemStack(Items.IRON_PICKAXE);
            tool.setDamageValue(17);
            tool.enchant(net.minecraft.world.item.enchantment.Enchantments.BLOCK_EFFICIENCY, 2);
            contents.setItem(capacity - 4, tool);
            require(helper, menu.clickMenuButton(player, 201) && menu.clickMenuButton(player, 100 + tier),
                "Could not set a one-row scrolling viewport");
            require(helper, SortSlots.topRight(menu, player) == menu.getSlot(8), "Wrong top-right slot");
            require(helper, InventoryOrdering.sort(player, menu, false, 0), "Sort rejected for " + tiers[tier]);
            require(helper, contents.getItem(0).is(Items.APPLE) && contents.getItem(0).getCount() == 50
                && contents.getItem(1).is(Items.DIRT) && contents.getItem(1).getCount() == 50
                && contents.getItem(2).is(Items.DIRT) && contents.getItem(2).getCount() == 10
                && ItemStack.matches(contents.getItem(3), tool), "Wrong item order, count or tag");
            for (int i = 4; i < capacity; i++) {
                require(helper, contents.getItem(i).is(Items.STONE) && contents.getItem(i).getCount() == 50,
                    "Changed existing full stacks");
            }
            require(helper, player.getInventory().getItem(9).getCount() == 3, "Player inventory changed");
            menu.removed(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = Stackpack.ID, template = "empty")
    public static void enderChannelsSortByOwnerAndSelection(GameTestHelper helper) {
        var owner = player(helper, "ArcaneOwner");
        var other = player(helper, "ArcaneOther");
        var first = place(helper, "ender", 1);
        var second = place(helper, "ender", 2);
        var menu = open(owner, first);
        var otherMenu = open(other, first);
        for (int channel = 1; channel <= 5; channel++) {
            menu.getSlot(80).set(new ItemStack(Items.APPLE, channel));
            otherMenu.getSlot(80).set(new ItemStack(Items.PAPER, channel));
            menu.clickMenuButton(owner, 1);
        }
        require(helper, !SortNetwork.trySort(owner, menu.containerId, menu.getStateId(), false, 0, 5),
            "Accepted a request for a stale channel");
        for (int channel = 1; channel <= 5; channel++) {
            require(helper, menu.getSlot(0).getItem().isEmpty() && menu.getSlot(80).getItem().getCount() == channel,
                "Contents changed before their channel was selected");
            require(helper, InventoryOrdering.sort(owner, menu, false, 0), "Ender sort rejected");
            require(helper, menu.getSlot(0).getItem().is(Items.APPLE) && menu.getSlot(0).getItem().getCount() == channel
                && menu.getSlot(80).getItem().isEmpty(), "Ender items failed to move exactly once");
            require(helper, otherMenu.getSlot(0).getItem().isEmpty()
                && otherMenu.getSlot(80).getItem().is(Items.PAPER) && otherMenu.getSlot(80).getItem().getCount() == channel,
                "Another player's storage changed");
            menu.clickMenuButton(owner, 1);
        }
        menu.removed(owner);
        otherMenu.removed(other);
        var sameChannel = open(owner, second);
        require(helper, sameChannel.getSlot(0).getItem().is(Items.APPLE)
            && sameChannel.getSlot(0).getItem().getCount() == 1, "Another chest must resolve the same personal channel");
        sameChannel.removed(owner);
        helper.succeed();
    }

    private static FakePlayer player(GameTestHelper helper, String name) {
        return new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), name));
    }

    private static BlockEntity place(GameTestHelper helper, String tier, int x) {
        var position = helper.absolutePos(new BlockPos(x, 1, 1));
        var block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("bausarcanos", "bau_" + tier));
        helper.getLevel().setBlock(position, block.defaultBlockState(), 3);
        return helper.getLevel().getBlockEntity(position);
    }

    private static AbstractContainerMenu open(FakePlayer player, BlockEntity chest) {
        var pos = chest.getBlockPos();
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        var menu = ((MenuProvider) chest).createMenu(1, player.getInventory(), player);
        player.containerMenu = menu;
        return menu;
    }

    private static void require(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
