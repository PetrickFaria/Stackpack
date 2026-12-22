package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraftforge.gametest.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraftforge.gametest.GameTestNamespace;
import net.minecraftforge.gametest.GameTestDontPrefix;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@GameTestNamespace(Stackpack.ID)
@GameTestDontPrefix
public final class StackingGameTests {
    private static final int[] COUNTS = {10, 25, 50, 64, 75, 100, 125, 127, 128, 150};

    private StackingGameTests() {}

    @GameTest(structure = "empty")
    public static void diskRoundTrip(GameTestHelper helper) throws IOException {
        for (int count : COUNTS) {
            ItemStack original = taggedStack(count);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            NbtIo.writeCompressed(GameTestSupport.saveStack(helper, original), bytes);
            ItemStack restored = GameTestSupport.loadStack(helper, NbtIo.readCompressed(
                new ByteArrayInputStream(bytes.toByteArray()), NbtAccounter.unlimitedHeap()));
            check(helper, restored.getCount() == count, "NBT count changed from " + count);
            check(helper, ItemStack.isSameItemSameComponents(original, restored), "NBT data changed");
        }
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void packetRoundTrip(GameTestHelper helper) {
        for (int count : COUNTS) {
            ItemStack original = taggedStack(count);
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            try {
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, original);
                ItemStack restored = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
                check(helper, restored.getCount() == count, "Packet count changed from " + count);
                check(helper, ItemStack.isSameItemSameComponents(original, restored), "Packet changed item data");
                check(helper, !buffer.isReadable(), "Packet left unread bytes");
                ClientboundContainerSetSlotPacket.STREAM_CODEC.encode(buffer, new ClientboundContainerSetSlotPacket(0, 1, 36, original));
                ItemStack fromSlot = ClientboundContainerSetSlotPacket.STREAM_CODEC.decode(buffer).getItem();
                check(helper, ItemStack.matches(original, fromSlot), "Container slot packet changed the stack");
            } finally {
                buffer.release();
            }
        }
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void playerPickupSplitsIntoTen(GameTestHelper helper) {
        Inventory inventory = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL).getInventory();
        ItemStack pearls = taggedStack(25);
        check(helper, inventory.add(pearls) && pearls.isEmpty(), "Pickup failed with free slots");
        check(helper, inventory.getItem(0).getCount() == 10, "Hotbar slot 0 must hold 10");
        check(helper, inventory.getItem(1).getCount() == 10, "Hotbar slot 1 must hold 10");
        check(helper, inventory.getItem(2).getCount() == 5, "The remainder must occupy a third slot");
        check(helper, ItemStack.isSameItemSameComponents(taggedStack(10), inventory.getItem(2)),
            "Pickup changed item NBT");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void chestQuickMoveHonorsCountAndTags(GameTestHelper helper) {
        BlockPos position = new BlockPos(1, 1, 1);
        helper.setBlock(position, Blocks.CHEST);
        Container chest = (Container) helper.getBlockEntity(position, net.minecraft.world.level.block.entity.BlockEntity.class);
        ItemStack distinct = new ItemStack(Items.ENDER_PEARL, 13);
        chest.setItem(0, distinct);
        ItemStack source = taggedStack(150);

        ChestTestMenu menu = new ChestTestMenu(chest);
        check(helper, menu.transfer(source), "Shift transfer made no progress");
        check(helper, source.isEmpty(), "Shift transfer left items despite free slots");
        check(helper, chest.getItem(0).getCount() == 13, "Distinct NBT was merged");
        for (int slot = 1; slot <= 3; slot++) {
            check(helper, chest.getItem(slot).getCount() == 50, "Chest stack must hold exactly 50");
            check(helper, ItemStack.isSameItemSameComponents(taggedStack(50), chest.getItem(slot)),
                "Chest stack must retain its NBT");
        }
        check(helper, chest.getItem(4).isEmpty(), "Shift transfer placed extra items");
        check(helper, menu.getSlot(0).getMaxStackSize(new ItemStack(Items.IRON_SWORD)) == 1,
            "Non-stackable items must remain limited to 1");
        helper.succeed();
    }

    @GameTest(structure = "empty")
    public static void hopperInsertionPreservesRemainder(GameTestHelper helper) {
        BlockPos position = new BlockPos(1, 1, 1);
        helper.setBlock(position, Blocks.HOPPER);
        Container hopper = (Container) helper.getBlockEntity(position, net.minecraft.world.level.block.entity.BlockEntity.class);
        for (int slot = 1; slot < hopper.getContainerSize(); slot++) {
            hopper.setItem(slot, new ItemStack(Items.STONE, 50));
        }
        hopper.setItem(0, taggedStack(48));

        ItemStack remaining = HopperBlockEntity.addItem(null, hopper, taggedStack(150), null);
        check(helper, hopper.getItem(0).getCount() == 50, "Hopper must fill the existing stack to 50");
        check(helper, remaining.getCount() == 148, "Hopper must return untransferred items");
        check(helper, ItemStack.isSameItemSameComponents(taggedStack(1), remaining),
            "Hopper must preserve item NBT");
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }

    private static ItemStack taggedStack(int count) {
        ItemStack item = new ItemStack(Items.ENDER_PEARL, count);
        GameTestSupport.putMarker(item, "Example", "preserve");
        return item;
    }

    private static final class ChestTestMenu extends AbstractContainerMenu {
        private ChestTestMenu(Container chest) {
            super(null, 0);
            for (int slot = 0; slot < chest.getContainerSize(); slot++) {
                addSlot(new Slot(chest, slot, 0, 0, Slot.Section.CONTAINER));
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
