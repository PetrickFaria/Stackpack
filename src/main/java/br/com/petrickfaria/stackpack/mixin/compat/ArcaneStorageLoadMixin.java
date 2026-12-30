package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.stack.StorageOverflow;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "br.com.petrick.bausarcanos.ArcaneInventory", remap = false)
abstract class ArcaneStorageLoadMixin {
    @Inject(method = "load", at = @At("TAIL"))
    private static void stackpack$redistributeSavedStacks(SimpleContainer inventory, ValueInput input, CallbackInfo callback) {
        if (StorageOverflow.redistribute(inventory)) {
            inventory.setChanged();
        }
    }
}
