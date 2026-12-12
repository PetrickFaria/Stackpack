package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.compat.InventoryProfilesSort;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.anti_ad.mc.ipnext.event.LockSlotsHandler", remap = false)
abstract class IpnLocksMixin {
    @Inject(method = "getLockedInvSlots", at = @At("RETURN"))
    private void stackpack$rememberLocks(CallbackInfoReturnable<Iterable<Integer>> result) {
        InventoryProfilesSort.readLocks(result.getReturnValue());
    }
}
