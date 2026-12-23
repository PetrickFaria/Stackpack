package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.Container;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TransportItemsBetweenContainers.class)
abstract class MobContainerTransferMixin {
    @Inject(method = "addItemsToContainer", at = @At("HEAD"), cancellable = true)
    private static void stackpack$insert(PathfinderMob mob, Container destination,
                                         CallbackInfoReturnable<ItemStack> result) {
        if (!StackLimits.isConventionalContainer(destination)) {
            return;
        }
        var handler = new InvWrapper(destination);
        ItemStack remainder = mob.getMainHandItem();
        for (int slot = 0; slot < handler.getSlots() && !remainder.isEmpty(); slot++) {
            remainder = handler.insertItem(slot, remainder, false);
        }
        result.setReturnValue(remainder);
    }
}
