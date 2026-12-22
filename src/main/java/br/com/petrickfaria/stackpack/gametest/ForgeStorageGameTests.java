package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackItem;
import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraftforge.gametest.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.inventory.RemoteSlot;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.gametest.GameTestNamespace;
import net.minecraftforge.gametest.GameTestDontPrefix;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

import java.util.stream.IntStream;

@GameTestNamespace(Stackpack.ID)
@GameTestDontPrefix
public final class ForgeStorageGameTests {
    private ForgeStorageGameTests() {}

    @GameTest(structure = "empty")
    public static void expandedHandlerMergesBeforeFilling(GameTestHelper helper) {
        TestChest chest = new TestChest(helper.getLevel().registryAccess(), position(helper), 81);
        IItemHandler handler = install(helper, chest);
        ItemStack seeds = taggedSeeds(225);
        ItemStack old = seeds.copy();
        old.setCount(43);
        chest.contents.setStackInSlot(74, old);
        ItemStack backpack = EmergencyStorageGameTests.backpackWithPayload(seeds);
        check(helper, handler.insertItem(0, backpack, true).isEmpty()
            && handler.getStackInSlot(0).isEmpty() && EmergencyStorage.count(backpack) == 225,
            "The simulated automation must leave both inventories unchanged");
        check(helper, handler.insertItem(0, backpack, false).isEmpty(), "Automation must insert the backpack");
        helper.runAfterDelay(2, () -> {
            check(helper, handler.getStackInSlot(74).getCount() == 50 && handler.getStackInSlot(5).getCount() == 18,
                "The existing stack must be filled before the five newly occupied slots");
            check(helper, sum(handler, Items.WHEAT_SEEDS) == 268 && EmergencyStorage.count(handler.getStackInSlot(0)) == 0,
                "The 81-slot handler must retain exactly the original and transferred items");
            check(helper, ItemStack.isSameItemSameComponents(handler.getStackInSlot(5), seeds), "Seed NBT must survive");
            helper.succeed();
        });
    }

    @GameTest(structure = "empty")
    public static void handlerRespectsFiltersAndActualRemainder(GameTestHelper helper) {
        TestChest chest = new TestChest(helper.getLevel().registryAccess(), position(helper), 5) {
            @Override
            boolean accepts(int slot, ItemStack stack) {
                return switch (slot) {
                    case 0 -> stack.getItem() instanceof BackpackItem;
                    case 2 -> stack.is(Items.MOSS_BLOCK);
                    case 3 -> stack.is(Items.WHEAT_SEEDS);
                    default -> false;
                };
            }

            @Override
            int capacity(int slot) {
                return slot == 2 ? 12 : 64;
            }

            @Override
            int actualMaximum(int slot) {
                return slot == 3 ? 7 : 64;
            }
        };
        IItemHandler handler = install(helper, chest);
        ItemStack backpack = EmergencyStorageGameTests.backpackWithPayload(taggedSeeds(225), new ItemStack(Items.MOSS_BLOCK, 20));
        GameTestSupport.putMarker(backpack, "NameMarker", "keep");
        chest.contents.setStackInSlot(0, backpack);
        helper.runAfterDelay(2, () -> {
            ItemStack remaining = handler.getStackInSlot(0);
            check(helper, handler.getStackInSlot(1).isEmpty() && handler.getStackInSlot(4).isEmpty(), "Locked slots must stay empty");
            check(helper, handler.getStackInSlot(2).getCount() == 12 && handler.getStackInSlot(3).getCount() == 7,
                "The filter, slot limit and acceptance of the actual insertion must all apply");
            check(helper, EmergencyStorage.count(remaining) == 226 && GameTestSupport.marker(remaining, "NameMarker").equals("keep"),
                "Only the 19 accepted items may leave the backpack and other NBT must be retained");
            check(helper, EmergencyStorage.count(backpack) == 245, "The handler input must never be modified by reference");
            helper.succeed();
        });
    }

    @GameTest(structure = "empty")
    public static void simultaneousInsertionsPersistWithoutRepeatedTransfers(GameTestHelper helper) {
        TestChest chest = new TestChest(helper.getLevel().registryAccess(), position(helper), 5);
        IItemHandler handler = install(helper, chest);
        ItemStack first = EmergencyStorageGameTests.backpackWithPayload(taggedSeeds(225));
        ItemStack second = EmergencyStorageGameTests.backpackWithPayload(new ItemStack(Items.MOSS_BLOCK, 25));
        handler.insertItem(0, first, false);
        handler.insertItem(1, second, false);
        chest.setChanged();
        helper.runAfterDelay(3, () -> {
            chest.setChanged();
            helper.runAfterDelay(2, () -> {
                TestChest restored = new TestChest(helper.getLevel().registryAccess(), chest.getBlockPos(), 5);
                var registries = helper.getLevel().registryAccess();
                restored.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries,
                    chest.saveWithoutMetadata(registries)));
                check(helper, sum(restored.contents, Items.WHEAT_SEEDS) == 150
                    && EmergencyStorage.count(restored.contents.getStackInSlot(0)) == 75,
                    "Three free slots must receive 150 seeds and persist the 75 remaining seeds");
                check(helper, sum(restored.contents, Items.MOSS_BLOCK) == 0
                    && EmergencyStorage.count(restored.contents.getStackInSlot(1)) == 25,
                    "A rejected payload must remain intact after coalesced and repeated events");
                check(helper, helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(chest.getBlockPos()).inflate(1)).isEmpty(),
                    "A storage insertion must never drop overflow");
                helper.succeed();
            });
        });
    }

    @GameTest(structure = "empty")
    public static void unsafeRoutingAndDiscardKeepThePayload(GameTestHelper helper) {
        BlockPos firstPos = new BlockPos(0, 1, 1);
        TestChest routing = new TestChest(helper.getLevel().registryAccess(), helper.absolutePos(firstPos), 6) {
            @Override
            int destination(int slot, ItemStack stack) {
                return stack.is(Items.WHEAT_SEEDS) ? 1 : slot;
            }
        };
        BlockPos secondPos = new BlockPos(2, 1, 1);
        TestChest discarding = new TestChest(helper.getLevel().registryAccess(), helper.absolutePos(secondPos), 6) {
            @Override
            boolean discards(ItemStack stack, boolean simulate) {
                return !simulate && stack.is(Items.WHEAT_SEEDS);
            }
        };
        IItemHandler first = install(helper, firstPos, routing);
        IItemHandler second = install(helper, secondPos, discarding);
        first.insertItem(0, EmergencyStorageGameTests.backpackWithPayload(taggedSeeds(225)), false);
        second.insertItem(0, EmergencyStorageGameTests.backpackWithPayload(taggedSeeds(225)), false);
        helper.runAfterDelay(2, () -> {
            check(helper, sum(first, Items.WHEAT_SEEDS) == 0 && EmergencyStorage.count(first.getStackInSlot(0)) == 225,
                "An inventory that ignores the selected slot must preserve the entire backpack payload");
            check(helper, sum(second, Items.WHEAT_SEEDS) == 0 && EmergencyStorage.count(second.getStackInSlot(0)) == 225,
                "Reported acceptance without a visible insertion must not erase the payload");
            helper.succeed();
        });
    }

    @GameTest(structure = "empty")
    public static void shiftClickIntoForgeSlots(GameTestHelper helper) {
        TestChest chest = new TestChest(helper.getLevel().registryAccess(), position(helper), 6);
        IItemHandler handler = install(helper, chest);
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.getInventory().setItem(0, EmergencyStorageGameTests.backpackWithPayload(taggedSeeds(51)));
        AbstractContainerMenu menu = forgeMenu(handler, player);
        AbstractContainerMenu observer = forgeMenu(handler, helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL));
        var firstView = new WireSlots(handler.getSlots() + 1, helper.getLevel().registryAccess());
        var secondView = new WireSlots(handler.getSlots() + 1, helper.getLevel().registryAccess());
        menu.setSynchronizer(firstView);
        observer.setSynchronizer(secondView);
        menu.clicked(handler.getSlots(), 0, ContainerInput.QUICK_MOVE, player);
        menu.broadcastChanges();
        observer.broadcastChanges();
        check(helper, EmergencyStorage.count(firstView.contents.get(0)) == 51
            && EmergencyStorage.count(secondView.contents.get(0)) == 51,
            "Both clients must receive the initial amount without the private payload list");
        helper.runAfterDelay(2, () -> {
            menu.broadcastChanges();
            observer.broadcastChanges();
            check(helper, player.getInventory().getItem(0).isEmpty() && sum(handler, Items.WHEAT_SEEDS) == 51
                && handler.getStackInSlot(1).getCount() == 50 && EmergencyStorage.count(handler.getStackInSlot(0)) == 0,
                "A Forge slot's Shift move must place and unpack the backpack without duplicating it");
            for (WireSlots view : new WireSlots[]{firstView, secondView}) {
                check(helper, EmergencyStorage.count(view.contents.get(0)) == 0 && view.contents.get(1).getCount() == 50
                    && view.contents.get(2).getCount() == 1 && !view.leakedPayload,
                    "Both views must receive the post-transfer slots through the real slot-packet codec");
            }
            helper.succeed();
        });
    }

    private static AbstractContainerMenu forgeMenu(IItemHandler handler, Player player) {
        return new AbstractContainerMenu(null, 0) {
            {
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                    addSlot(new SlotItemHandler(handler, slot, 0, 0));
                }
                addSlot(new Slot(player.getInventory(), 0, 0, 0, Slot.Section.CONTAINER));
            }

            @Override
            public ItemStack quickMoveStack(Player mover, int slot) {
                if (slot != handler.getSlots()) {
                    return ItemStack.EMPTY;
                }
                Slot selected = getSlot(slot);
                ItemStack item = selected.getItem();
                ItemStack original = item.copy();
                if (!moveItemStackTo(item, 0, handler.getSlots(), false)) {
                    return ItemStack.EMPTY;
                }
                selected.set(ItemStack.EMPTY);
                return original;
            }

            @Override
            public boolean stillValid(Player mover) {
                return true;
            }
        };
    }

    private static BlockPos position(GameTestHelper helper) {
        return helper.absolutePos(new BlockPos(1, 1, 1));
    }

    private static IItemHandler install(GameTestHelper helper, TestChest chest) {
        return install(helper, new BlockPos(1, 1, 1), chest);
    }

    private static IItemHandler install(GameTestHelper helper, BlockPos relative, TestChest chest) {
        helper.setBlock(relative, Blocks.CHEST);
        helper.getLevel().setBlockEntity(chest);
        return chest.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
    }

    private static ItemStack taggedSeeds(int count) {
        ItemStack result = new ItemStack(Items.WHEAT_SEEDS, count);
        GameTestSupport.putMarker(result, "Variety", "forge_test");
        return result;
    }

    private static int sum(IItemHandler inventory, Item item) {
        return IntStream.range(0, inventory.getSlots()).mapToObj(inventory::getStackInSlot)
            .filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }

    private static final class WireSlots implements ContainerSynchronizer {
        private final NonNullList<ItemStack> contents;
        private boolean leakedPayload;
        private final RegistryAccess registries;

        WireSlots(int size, RegistryAccess registries) {
            this.registries = registries;
            contents = NonNullList.withSize(size, ItemStack.EMPTY);
        }

        @Override
        public void sendInitialData(AbstractContainerMenu menu, List<ItemStack> slots, ItemStack carried, int[] data) {
            for (int slot = 0; slot < slots.size(); slot++) {
                sendSlotChange(menu, slot, slots.get(slot));
            }
        }

        @Override
        public void sendSlotChange(AbstractContainerMenu menu, int slot, ItemStack stack) {
            RegistryFriendlyByteBuf packet = new RegistryFriendlyByteBuf(Unpooled.buffer(), registries);
            try {
                ClientboundContainerSetSlotPacket.STREAM_CODEC.encode(packet,
                    new ClientboundContainerSetSlotPacket(menu.containerId, 0, slot, stack));
                ItemStack received = ClientboundContainerSetSlotPacket.STREAM_CODEC.decode(packet).getItem();
                leakedPayload |= !GameTestSupport.payload(received).isEmpty();
                contents.set(slot, received);
            } finally {
                packet.release();
            }
        }

        @Override
        public void sendCarriedChange(AbstractContainerMenu menu, ItemStack stack) {}

        @Override
        public void sendDataChange(AbstractContainerMenu menu, int slot, int value) {}

        @Override
        public RemoteSlot createSlot() {
            return new RemoteSlot.Synchronized(component -> component.hashCode());
        }
    }

    private static class TestChest extends BlockEntity {
        final ItemStackHandler contents;
        private final LazyOptional<IItemHandler> capability;
        private final RegistryAccess registries;

        TestChest(RegistryAccess registries, BlockPos pos, int slots) {
            super(BlockEntityTypes.CHEST, pos, Blocks.CHEST.defaultBlockState());
            this.registries = registries;
            contents = new ItemStackHandler(slots) {
                @Override
                protected void onContentsChanged(int slot) {
                    setChanged();
                }

                @Override
                public ItemStack getStackInSlot(int slot) {
                    return super.getStackInSlot(slot).copy();
                }

                @Override
                public int getSlotLimit(int slot) {
                    return capacity(slot);
                }

                @Override
                public boolean isItemValid(int slot, ItemStack stack) {
                    return accepts(slot, stack);
                }

                @Override
                public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                    if (discards(stack, simulate)) {
                        return ItemStack.EMPTY;
                    }
                    slot = destination(slot, stack);
                    int maximum = actualMaximum(slot);
                    if (simulate || stack.getCount() <= maximum) {
                        return super.insertItem(slot, stack, simulate);
                    }
                    ItemStack remainder = stack.copy();
                    ItemStack offered = remainder.split(maximum);
                    remainder.grow(super.insertItem(slot, offered, false).getCount());
                    return remainder;
                }
            };
            capability = LazyOptional.of(() -> contents);
        }

        boolean accepts(int slot, ItemStack stack) {
            return true;
        }

        int capacity(int slot) {
            return 64;
        }

        int actualMaximum(int slot) {
            return 64;
        }

        int destination(int slot, ItemStack stack) {
            return slot;
        }

        boolean discards(ItemStack stack, boolean simulate) {
            return false;
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            return cap == ForgeCapabilities.ITEM_HANDLER ? capability.cast() : super.getCapability(cap, side);
        }

        @Override
        protected void saveAdditional(ValueOutput output) {
            super.saveAdditional(output);
            output.store("TestItems", CompoundTag.CODEC, contents.serializeNBT(registries));
        }

        @Override
        protected void loadAdditional(ValueInput input) {
            super.loadAdditional(input);
            input.read("TestItems", CompoundTag.CODEC).ifPresent(tag -> contents.deserializeNBT(registries, tag));
        }
    }
}
