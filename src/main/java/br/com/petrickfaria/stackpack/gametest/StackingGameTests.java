package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@GameTestHolder(Stackpack.ID)
@PrefixGameTestTemplate(false)
public final class StackingGameTests {
    private static final int[] COUNTS = {10, 25, 50, 64, 75, 100, 125, 127, 128, 150};

    private StackingGameTests() {}

    @GameTest(template = "empty")
    public static void diskRoundTrip(GameTestHelper helper) throws IOException {
        for (int count : COUNTS) {
            ItemStack original = taggedStack(count);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            NbtIo.writeCompressed(original.save(new CompoundTag()), bytes);
            ItemStack restored = ItemStack.of(NbtIo.readCompressed(new ByteArrayInputStream(bytes.toByteArray())));
            helper.assertTrue(restored.getCount() == count, "NBT count changed from " + count);
            helper.assertTrue(ItemStack.isSameItemSameTags(original, restored), "NBT data changed");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void packetRoundTrip(GameTestHelper helper) {
        for (int count : COUNTS) {
            ItemStack original = taggedStack(count);
            FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
            try {
                buffer.writeItem(original);
                ItemStack restored = buffer.readItem();
                helper.assertTrue(restored.getCount() == count, "Packet count changed from " + count);
                helper.assertTrue(ItemStack.isSameItemSameTags(original, restored), "Packet changed item data");
                helper.assertTrue(!buffer.isReadable(), "Packet left unread bytes");
            } finally {
                buffer.release();
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void playerPickupSplitsIntoTen(GameTestHelper helper) {
        Inventory inventory = helper.makeMockPlayer().getInventory();
        ItemStack pearls = taggedStack(25);
        helper.assertTrue(inventory.add(pearls) && pearls.isEmpty(), "Pickup failed with free slots");
        helper.assertTrue(inventory.getItem(0).getCount() == 10, "Hotbar slot 0 must hold 10");
        helper.assertTrue(inventory.getItem(1).getCount() == 10, "Hotbar slot 1 must hold 10");
        helper.assertTrue(inventory.getItem(2).getCount() == 5, "The remainder must occupy a third slot");
        helper.assertTrue(ItemStack.isSameItemSameTags(taggedStack(10), inventory.getItem(2)),
            "Pickup changed item NBT");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void chestQuickMoveHonorsCountAndTags(GameTestHelper helper) {
        BlockPos position = new BlockPos(1, 1, 1);
        helper.setBlock(position, Blocks.CHEST);
        Container chest = (Container) helper.getBlockEntity(position);
        ItemStack distinct = new ItemStack(Items.ENDER_PEARL, 13);
        chest.setItem(0, distinct);
        ItemStack source = taggedStack(150);

        ChestTestMenu menu = new ChestTestMenu(chest);
        helper.assertTrue(menu.transfer(source), "Shift transfer made no progress");
        helper.assertTrue(source.isEmpty(), "Shift transfer left items despite free slots");
        helper.assertTrue(chest.getItem(0).getCount() == 13, "Distinct NBT was merged");
        for (int slot = 1; slot <= 3; slot++) {
            helper.assertTrue(chest.getItem(slot).getCount() == 50, "Chest stack must hold exactly 50");
            helper.assertTrue(ItemStack.isSameItemSameTags(taggedStack(50), chest.getItem(slot)),
                "Chest stack must retain its NBT");
        }
        helper.assertTrue(chest.getItem(4).isEmpty(), "Shift transfer placed extra items");
        helper.assertTrue(menu.getSlot(0).getMaxStackSize(new ItemStack(Items.IRON_SWORD)) == 1,
            "Non-stackable items must remain limited to 1");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void hopperInsertionPreservesRemainder(GameTestHelper helper) {
        BlockPos position = new BlockPos(1, 1, 1);
        helper.setBlock(position, Blocks.HOPPER);
        Container hopper = (Container) helper.getBlockEntity(position);
        for (int slot = 1; slot < hopper.getContainerSize(); slot++) {
            hopper.setItem(slot, new ItemStack(Items.STONE, 50));
        }
        hopper.setItem(0, taggedStack(48));

        ItemStack remaining = HopperBlockEntity.addItem(null, hopper, taggedStack(150), null);
        helper.assertTrue(hopper.getItem(0).getCount() == 50, "Hopper must fill the existing stack to 50");
        helper.assertTrue(remaining.getCount() == 148, "Hopper must return untransferred items");
        helper.assertTrue(ItemStack.isSameItemSameTags(taggedStack(1), remaining),
            "Hopper must preserve item NBT");
        helper.succeed();
    }

    private static ItemStack taggedStack(int count) {
        ItemStack item = new ItemStack(Items.ENDER_PEARL, count);
        item.getOrCreateTag().putString("Example", "preserve");
        return item;
    }

    private static final class ChestTestMenu extends AbstractContainerMenu {
        private ChestTestMenu(Container chest) {
            super(null, 0);
            for (int slot = 0; slot < chest.getContainerSize(); slot++) {
                addSlot(new Slot(chest, slot, 0, 0));
            }
        }

        private boolean transfer(ItemStack stack) {
            return moveItemStackTo(stack, 0, slots.size(), false);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }
}
