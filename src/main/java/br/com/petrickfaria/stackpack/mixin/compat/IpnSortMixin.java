package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.client.SortButtonEvents;
import br.com.petrickfaria.stackpack.compat.InventoryProfilesSort;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.anti_ad.mc.ipnext.inventory.InnerActions", remap = false)
abstract class IpnSortMixin {
    @Inject(method = "innerDoSort", at = @At("HEAD"), cancellable = true)
    private void stackpack$begin(@Coerce Object rule, @Coerce Object postAction, boolean skipMoves,
                                 AbstractContainerMenu menu, CallbackInfo callback) {
        if (SortButtonEvents.isPending() || !InventoryProfilesSort.begin(Minecraft.getInstance().player, menu)) {
            callback.cancel();
        }
    }

    // IPN's public entry point catches Throwable from the planner before reaching this return.
    @Inject(method = "doSort", at = @At("RETURN"))
    private void stackpack$end(CallbackInfoReturnable<Object> callback) {
        InventoryProfilesSort.end();
    }
}
