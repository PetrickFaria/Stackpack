package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.mixin.SlotPositionAccessor;
import br.com.petrickfaria.stackpack.sort.StorageSortAccess;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "br.com.petrick.bausarcanos.ArcaneScreen", remap = false)
abstract class ArcaneScreenSlotsMixin {
    @Inject(method = "geometry", at = @At("TAIL"))
    private void stackpack$alignSlotsWithTexture(CallbackInfo callback) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (!(menu instanceof StorageSortAccess storage)) {
            return;
        }
        var grid = storage.stackpack$storageGrid();
        for (var slot : grid) {
            // The atlas starts each row at its border. Items start one pixel inside it.
            int rowBorder = 48 + slot.index / 9 * 18;
            ((SlotPositionAccessor) slot).stackpack$setY(rowBorder + 1);
        }
        for (var slot : menu.slots) {
            if (slot.container instanceof Inventory) {
                // geometry() has just reset the player slots through ArcaneMenu.layout().
                ((SlotPositionAccessor) slot).stackpack$setY(slot.y + 1);
            }
        }
    }
}
