package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.compat.InventoryProfilesSort;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Pseudo
@Mixin(targets = "org.anti_ad.mc.ipnext.inventory.ContainerClicker", remap = false)
abstract class IpnClickerMixin {
    @ModifyVariable(method = "executeClicks", at = @At("HEAD"), argsOnly = true)
    private int stackpack$keepBatchTogether(int interval) {
        return InventoryProfilesSort.clickInterval(interval);
    }

    @Inject(method = "executeClicks", at = @At("HEAD"), cancellable = true)
    private void stackpack$rejectUnsafeBatch(List<?> clicks, int interval, CallbackInfo callback) {
        if (!InventoryProfilesSort.canExecute()) {
            callback.cancel();
        }
    }
}
