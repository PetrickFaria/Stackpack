package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import br.com.petrickfaria.stackpack.backpack.StorageBackpackEvents;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import br.com.petrickfaria.stackpack.stack.PhysicalContainerAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.neoforged.neoforge.transfer.item.VanillaContainerWrapper$SlotWrapper", remap = false)
abstract class VanillaContainerSlotMixin {
    @Shadow @Final private int index;
    @Shadow @Final private VanillaContainerWrapper this$0;

    @Inject(method = "getCapacity", at = @At("RETURN"), cancellable = true)
    private void stackpack$capacity(ItemResource resource, CallbackInfoReturnable<Integer> result) {
        Container container = ((PhysicalContainerAccess) this$0).stackpack$container();
        if (!(container instanceof Inventory) && !StackLimits.isConventionalContainer(container)
            || (index == 1 && container instanceof AbstractFurnaceBlockEntity && resource.is(Items.BUCKET))) {
            return;
        }
        if (!resource.isEmpty() && result.getReturnValueI()
            < Math.min(container.getMaxStackSize(), resource.getMaxStackSize())) {
            return;
        }
        result.setReturnValue(resource.isEmpty() ? StackLimits.containerSlotLimit(container, index)
            : StackLimits.forContainer(resource.toStack(), container, index));
    }
    @Inject(method = "onRootCommit(Lnet/minecraft/world/item/ItemStack;)V", at = @At("TAIL"))
    private void stackpack$minecartCommit(ItemStack previous, CallbackInfo callback) {
        if (((PhysicalContainerAccess) this$0).stackpack$container() instanceof AbstractMinecartContainer cart) {
            StorageBackpackEvents.minecartChanged(cart);
        }
    }
}
