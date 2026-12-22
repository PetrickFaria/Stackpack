package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraftforge.gametest.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraftforge.gametest.GameTestNamespace;
import net.minecraftforge.gametest.GameTestDontPrefix;

import java.util.UUID;

@GameTestNamespace(Stackpack.ID)
@GameTestDontPrefix
public final class VanillaCompatibilityGameTests {
    private VanillaCompatibilityGameTests() {}

    @GameTest(structure = "empty", maxTicks = 500)
    public static void cookingMachinesRespectTheirOutputLimits(GameTestHelper helper) {
        Container furnace = cookingMachine(helper, new BlockPos(0, 1, 1), Blocks.FURNACE, Items.SAND, Items.GLASS);
        Container blastFurnace = cookingMachine(helper, new BlockPos(1, 1, 1), Blocks.BLAST_FURNACE,
            Items.RAW_IRON, Items.IRON_INGOT);
        Container smoker = cookingMachine(helper, new BlockPos(2, 1, 1), Blocks.SMOKER,
            Items.BEEF, Items.COOKED_BEEF);

        helper.runAtTickTime(420, () -> {
            for (Container machine : new Container[] {furnace, blastFurnace, smoker}) {
                require(helper, machine.getMaxStackSize() == 50 && machine.getItem(2).getCount() == 50,
                    "Cooking output must stop at 50");
                require(helper, machine.getItem(0).getCount() == 1,
                    "The remaining ingredient must not be consumed while output is full");
            }
            helper.succeed();
        });
    }

    @GameTest(structure = "empty")
    public static void dropperInsertsExactlyOneItem(GameTestHelper helper) {
        BlockPos dropperPos = new BlockPos(1, 1, 1);
        BlockPos chestPos = dropperPos.east();
        helper.setBlock(dropperPos, Blocks.DROPPER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        helper.setBlock(chestPos, Blocks.CHEST);
        Container dropper = (Container) helper.getBlockEntity(dropperPos, net.minecraft.world.level.block.entity.BlockEntity.class);
        Container chest = (Container) helper.getBlockEntity(chestPos, net.minecraft.world.level.block.entity.BlockEntity.class);
        dropper.setItem(0, new ItemStack(Items.ENDER_PEARL, 50));
        chest.setItem(0, new ItemStack(Items.ENDER_PEARL, 49));
        helper.setBlock(dropperPos.west(), Blocks.REDSTONE_BLOCK);
        helper.runAtTickTime(10, () -> {
            require(helper, dropper.getItem(0).getCount() == 49 && chest.getItem(0).getCount() == 50,
                "A dropper pulse must move one pearl to the chest and preserve the source remainder");
            helper.succeed();
        });
    }

    @GameTest(structure = "empty")
    public static void merchantTradeConsumesTheRecipePrice(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        Villager villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(1, 1, 1));
        MerchantOffer offer = new MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD, 3),
            new ItemStack(Items.APPLE), 5, 2, 0);
        villager.getOffers().clear();
        villager.getOffers().add(offer);
        villager.setTradingPlayer(player);
        MerchantMenu menu = new MerchantMenu(0, player.getInventory(), villager);
        menu.setSelectionHint(0);
        menu.getSlot(0).set(new ItemStack(Items.EMERALD, 10));
        menu.clicked(2, 0, ContainerInput.PICKUP, player);

        require(helper, offer.getUses() == 1 && menu.getSlot(0).getItem().getCount() == 7,
            "One trade must consume three emeralds and increment the offer once");
        require(helper, menu.getCarried().is(Items.APPLE) && menu.getCarried().getCount() == 1,
            "One trade must return exactly one apple");
        villager.setTradingPlayer(null);
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void droppedItemsTransferBetweenDifferentTiers(GameTestHelper helper) {
        TestPlayer sender = new TestPlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "StackpackSender"));
        TestPlayer receiver = new TestPlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "StackpackReceiver"));
        BackpackWearer.equipment(sender).setItem(0, new ItemStack(Backpacks.NETHERITE.get()));
        BackpackWearer.equipment(receiver).setItem(0, new ItemStack(Backpacks.LEATHER.get()));
        BlockPos position = helper.absolutePos(new BlockPos(1, 1, 1));
        sender.setPos(position.getX() + 0.5, position.getY(), position.getZ() + 0.5);
        receiver.setPos(sender.getX(), sender.getY(), sender.getZ());

        ItemStack stack = new ItemStack(Items.ENDER_PEARL, 150);
        GameTestSupport.putMarker(stack, "Example", "player transfer");
        ItemStack expected = stack.copy();
        sender.getInventory().setItem(0, stack);
        ItemEntity drop = sender.drop(sender.getInventory().removeItem(0, 150), false, net.minecraft.util.Prediction.SERVER_ONLY);
        require(helper, drop != null && drop.getItem().getCount() == 150, "The dropped entity must retain its count");
        drop.setNoPickUpDelay();
        drop.playerTouch(receiver);

        int pickedUp = 0;
        for (ItemStack slot : receiver.getInventory().getNonEquipmentItems()) {
            if (slot.is(Items.ENDER_PEARL)) {
                require(helper, slot.getCount() == 25 && ItemStack.isSameItemSameComponents(slot, expected),
                    "Each received stack must match the receiver's 25-item capacity and preserve its tags");
                pickedUp += slot.getCount();
            }
        }
        require(helper, pickedUp == 150 && drop.isRemoved() && sender.getInventory().isEmpty(),
            "The transfer must conserve all 150 without leaving a second copy");
        helper.succeed();
    }

    private static Container cookingMachine(GameTestHelper helper, BlockPos position, Block block,
                                             Item ingredient, Item result) {
        helper.setBlock(position, block);
        Container machine = (Container) helper.getBlockEntity(position, net.minecraft.world.level.block.entity.BlockEntity.class);
        machine.setItem(0, new ItemStack(ingredient, 2));
        machine.setItem(1, new ItemStack(Items.COAL));
        machine.setItem(2, new ItemStack(result, 49));
        require(helper, !machine.canPlaceItem(1, new ItemStack(Items.DIAMOND)),
            "The fuel slot must reject non-fuel items");
        return machine;
    }

    private static void require(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
