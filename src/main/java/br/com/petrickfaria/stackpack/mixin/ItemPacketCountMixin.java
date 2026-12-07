package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackCount;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(FriendlyByteBuf.class)
abstract class ItemPacketCountMixin {
    @ModifyArg(method = "readItem", index = 1, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;<init>(Lnet/minecraft/world/level/ItemLike;I)V"))
    private int stackpack$decodeUnsignedCount(int signedCount) {
        return StackCount.fromPacket(signedCount);
    }
}
