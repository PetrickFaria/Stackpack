package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.compat.InventoryProfilesSort;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.anti_ad.mc.ipnext.inventory.sandbox.ContainerSandbox", remap = false)
abstract class IpnSandboxMixin {
    @Inject(method = "addClick", at = @At("HEAD"))
    private void stackpack$checkClick(int index, int button, CallbackInfo callback) {
        InventoryProfilesSort.checkClick(index);
    }
}
