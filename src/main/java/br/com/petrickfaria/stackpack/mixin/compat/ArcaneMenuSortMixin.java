package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.sort.StorageSortAccess;
import br.com.petrickfaria.stackpack.stack.ContextualSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.wrapper.InvWrapper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.ArrayList;
import java.util.List;

@Pseudo
@Mixin(targets = "br.com.petrick.bausarcanos.ArcaneMenu", remap = false)
abstract class ArcaneMenuSortMixin implements StorageSortAccess {
    private static final int COLUMNS = 9;

    @Shadow @Final public Inventory playerInv;
    @Shadow @Final public BlockPos pos;
    @Shadow public abstract int visibleRows();
    @Shadow public abstract int channel();

    @Shadow
    private Container storage() {
        throw new AssertionError();
    }

    @Override
    public List<Slot> stackpack$storageGrid() {
        var menu = (AbstractContainerMenu) (Object) this;
        // The viewport always starts at the same GUI coordinates, including when scrolled.
        return menu.slots.subList(0, visibleRows() * COLUMNS);
    }

    @Override
    public int stackpack$storageSelection() {
        return channel();
    }

    @Override
    public List<Slot> stackpack$storageSlots() {
        var level = playerInv.player.level();
        if (level.isClientSide() || !level.hasChunkAt(pos)) {
            return List.of();
        }
        var chest = level.getBlockEntity(pos);
        if (chest == null || chest.isRemoved()) {
            return List.of();
        }
        if (!(chest.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null) instanceof InvWrapper local)) {
            return List.of();
        }

        Container contents = storage();
        int exposedSlots = local.getSlots();
        // Local tiers expose only their current capacity. Ender chests expose zero slots to automation
        // and the menu resolves the selected channel from its owner's UUID on the server.
        int capacity = contents == local.getInv() ? exposedSlots : contents.getContainerSize();
        if (capacity <= 0 || capacity > contents.getContainerSize()
            || (contents != local.getInv() && (exposedSlots != 0 || channel() < 1 || channel() > 5))) {
            return List.of();
        }
        var slots = new ArrayList<Slot>(capacity);
        for (int index = 0; index < capacity; index++) {
            Slot slot = new Slot(contents, index, 0, 0, Slot.Section.CONTAINER);
            ContextualSlot.of(slot).stackpack$markStorageView();
            slots.add(slot);
        }
        return slots;
    }
}
