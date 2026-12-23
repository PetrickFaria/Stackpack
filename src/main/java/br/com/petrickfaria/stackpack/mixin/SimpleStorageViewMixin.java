package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import br.com.petrickfaria.stackpack.stack.StorageView;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SimpleContainer.class)
abstract class SimpleStorageViewMixin implements StorageView {
    @Unique private boolean stackpack$physicalStorage;

    @Override
    public void stackpack$markPhysical() {
        stackpack$physicalStorage = true;
    }

    @Redirect(method = {"setItem(ILnet/minecraft/world/item/ItemStack;Z)V", "moveItemsBetweenStacks"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/SimpleContainer;getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I"))
    private int stackpack$limitPhysicalWrites(SimpleContainer target, ItemStack stack) {
        return stackpack$physicalStorage ? StackLimits.forContainer(stack, target) : target.getMaxStackSize(stack);
    }
}
