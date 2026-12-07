package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.wrapper.InvWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = InvWrapper.class, remap = false)
abstract class InvWrapperLimitMixin {
    @Shadow public abstract Container getInv();

    @Redirect(method = "insertItem", at = @At(value = "INVOKE", remap = true,
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private int stackpack$wrapperLimit(ItemStack stack) {
        return StackLimits.forContainer(stack, getInv());
    }
}
