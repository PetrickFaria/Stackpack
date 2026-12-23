package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.compat.InventoryProfilesSort;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = {
    "org.anti_ad.mc.ipnext.inventory.action.MiscKt",
    "org.anti_ad.mc.ipnext.inventory.action.SubTrackerActionsKt",
    "org.anti_ad.mc.ipnext.inventory.sandbox.diffcalculator.GenericDiffCalculatorInstance",
    "org.anti_ad.mc.ipnext.item.ItemStackExtensionsKt",
    "org.anti_ad.mc.ipnext.item.ItemTypeExtensionsKt"
}, remap = false)
abstract class IpnCapacityMixin {
    // IPN 2.2.5 inlines the same Kotlin maxCount property into its planner and click simulator.
    @Redirect(method = "*", at = @At(value = "INVOKE", remap = true,
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private static int stackpack$sortLimit(ItemStack stack) {
        return InventoryProfilesSort.limit(stack.getMaxStackSize());
    }
}
