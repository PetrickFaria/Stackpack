package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CompoundContainer.class)
abstract class CombinedStorageBackpackInsertionMixin {
    @Shadow @Final private Container container1;
    @Shadow @Final private Container container2;

    @Redirect(method = "setItem", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/Container;setItem(ILnet/minecraft/world/item/ItemStack;)V"), require = 2)
    private void stackpack$insertAcrossBothHalves(Container half, int halfSlot, ItemStack backpack,
                                                 int fullSlot, ItemStack incoming) {
        EmergencyStorage.insertIntoCombinedStorage((CompoundContainer) (Object) this, container1, container2,
            half, fullSlot, halfSlot, backpack);
    }
}
