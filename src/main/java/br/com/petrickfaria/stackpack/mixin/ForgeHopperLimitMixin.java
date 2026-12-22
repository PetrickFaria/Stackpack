package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraftforge.items.VanillaInventoryCodeHooks;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = VanillaInventoryCodeHooks.class, remap = false)
abstract class ForgeHopperLimitMixin {
    @Redirect(method = "extractHook", at = @At(value = "INVOKE", remap = true,
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private static int stackpack$hopperLimit(ItemStack stack, Level level, Hopper destination) {
        return StackLimits.forContainer(stack, destination);
    }
}
