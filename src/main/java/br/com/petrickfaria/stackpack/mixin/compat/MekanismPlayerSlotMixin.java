package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "mekanism.common.inventory.container.slot.InsertableSlot", remap = false)
abstract class MekanismPlayerSlotMixin {
    @Inject(method = {"getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I",
        "m_5866_(Lnet/minecraft/world/item/ItemStack;)I"}, at = @At("RETURN"), cancellable = true)
    private void stackpack$playerCapacity(ItemStack stack, CallbackInfoReturnable<Integer> result) {
        Slot slot = (Slot) (Object) this;
        if (slot.container instanceof Inventory) {
            result.setReturnValue(StackLimits.forItem(stack.getMaxStackSize(), slot.getMaxStackSize()));
        }
    }
}
