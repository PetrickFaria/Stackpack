package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.compat.InventoryProfilesSort;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = {
    "org.anti_ad.mc.ipnext.inventory.data.ItemStat$GroupEntry",
    "org.anti_ad.mc.ipnext.inventory.sandbox.diffcalculator.GenericDiffCalculatorInstance$slotForEnoughRoom$2",
    "org.anti_ad.mc.ipnext.inventory.sandbox.diffcalculator.ScoreBasedDualDiffCalculatorInstance",
    "org.anti_ad.mc.ipnext.inventory.sandbox.diffcalculator.SimpleDiffCalculatorInstance",
    "org.anti_ad.mc.ipnext.item.ItemStack"
}, remap = false)
abstract class IpnInstanceCapacityMixin {
    // IPN 1.10.20 inlines the same Kotlin maxCount property into its planner and click simulator.
    @Redirect(method = "*", at = @At(value = "INVOKE", remap = true,
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private int stackpack$sortLimit(ItemStack stack) {
        return InventoryProfilesSort.limit(stack.getMaxStackSize());
    }
}
