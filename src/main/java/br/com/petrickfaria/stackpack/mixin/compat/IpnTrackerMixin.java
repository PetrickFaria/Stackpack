package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.compat.InventoryProfilesSort;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;

@Pseudo
@Mixin(targets = "org.anti_ad.mc.ipnext.inventory.AdvancedContainer$TrackerDsl", remap = false)
abstract class IpnTrackerMixin {
    @ModifyArg(method = "getAsSubTracker", index = 0, at = @At(value = "INVOKE",
        target = "Lorg/anti_ad/mc/ipnext/inventory/data/MutableItemTracker;subTracker(Ljava/util/List;)Lorg/anti_ad/mc/ipnext/inventory/data/MutableSubTracker;"))
    private List<Integer> stackpack$select(List<Integer> indices) {
        return InventoryProfilesSort.select(indices);
    }
}
