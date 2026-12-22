package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.migration.LegacyItemData;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
abstract class ItemStackCountMixin {
    // The stream codec already uses a VarInt. Only the persistent codec has the vanilla limit of 99.
    @ModifyArg(method = "lambda$static$1", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/util/ExtraCodecs;intRange(II)Lcom/mojang/serialization/Codec;"), index = 1)
    private static int stackpack$storedCountLimit(int vanillaLimit) {
        return StackLimits.MAXIMUM;
    }

    @Inject(method = "lambda$static$0", at = @At("RETURN"), cancellable = true)
    private static void stackpack$readLegacyItems(Codec<ItemStack> recursive, CallbackInfoReturnable<MapCodec<ItemStack>> callback) {
        callback.setReturnValue(LegacyItemData.withLegacyDecoding(callback.getReturnValue()));
    }

    @Redirect(method = "validateStrict", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private static int stackpack$validateCount(ItemStack stack) {
        return StackLimits.forItem(stack.getMaxStackSize(), StackLimits.MAXIMUM);
    }
}
