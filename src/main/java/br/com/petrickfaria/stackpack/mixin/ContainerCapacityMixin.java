package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Container.class)
public interface ContainerCapacityMixin {
    @Inject(method = "getMaxStackSize()I", at = @At("RETURN"), cancellable = true)
    private void stackpack$defaultStorageLimit(CallbackInfoReturnable<Integer> result) {
        if (StackLimits.isConventionalContainer((Container) this)) {
            result.setReturnValue(Math.min(result.getReturnValueI(), StackLimits.STORAGE));
        }
    }

    @Inject(method = "getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I", at = @At("RETURN"), cancellable = true)
    private void stackpack$defaultItemLimit(ItemStack item, CallbackInfoReturnable<Integer> result) {
        Container container = (Container) this;
        if (StackLimits.isConventionalContainer(container)) {
            result.setReturnValue(StackLimits.forItem(item.getMaxStackSize(),
                Math.min(container.getMaxStackSize(), StackLimits.STORAGE)));
        }
    }
}
