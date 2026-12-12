package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.compat.InventoryProfilesSort;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;

@Pseudo
@Mixin(targets = {"org.anti_ad.mc.ipnext.inventory.AreaTypes$itemStorage$1",
    "org.anti_ad.mc.ipnext.inventory.AreaTypes$sortableItemStorage$1"}, remap = false)
abstract class IpnAreaMixin {
    @ModifyArg(method = "getItemArea", index = 2, at = @At(value = "INVOKE", target =
        "Lorg/anti_ad/mc/ipnext/inventory/ItemArea$Companion;invoke$default(Lorg/anti_ad/mc/ipnext/inventory/ItemArea$Companion;Ljava/util/List;Ljava/util/List;ZILjava/lang/Object;)Lorg/anti_ad/mc/ipnext/inventory/ItemArea;"))
    private List<Integer> stackpack$filterStorage(List<Integer> indices) {
        InventoryProfilesSort.filterStorage(indices);
        return indices;
    }
}
