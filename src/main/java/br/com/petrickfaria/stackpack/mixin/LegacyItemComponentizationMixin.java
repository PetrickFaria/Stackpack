package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.migration.LegacyItemData;
import com.mojang.serialization.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.util.datafix.fixes.ItemStackComponentizationFix$ItemStackData")
abstract class LegacyItemComponentizationMixin {
    @Inject(method = "write", at = @At("RETURN"), cancellable = true)
    private void stackpack$keepExactCount(CallbackInfoReturnable<Dynamic<?>> callback) {
        // Restore the count before world optimization can save the converted NBT without reading an item.
        callback.setReturnValue(LegacyItemData.restoreExactCount(callback.getReturnValue()));
    }
}
