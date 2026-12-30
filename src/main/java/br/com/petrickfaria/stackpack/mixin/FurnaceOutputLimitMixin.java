package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractFurnaceBlockEntity.class)
abstract class FurnaceOutputLimitMixin {
    @Redirect(method = "canBurn", at = @At(value = "INVOKE", ordinal = 1,
        target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z"))
    private static boolean stackpack$rejectOversizedResult(ItemStack result, RegistryAccess registries,
        RecipeHolder<? extends AbstractCookingRecipe> recipe, SingleRecipeInput input, NonNullList<ItemStack> items, int capacity) {
        int limit = StackLimits.forItem(result.getMaxStackSize(), Math.min(capacity, StackLimits.STORAGE));
        return result.isEmpty() || result.getCount() > limit - items.get(2).getCount();
    }

    @Redirect(method = "canBurn", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private static int stackpack$outputLimit(ItemStack result) {
        return StackLimits.forItem(result.getMaxStackSize(), StackLimits.STORAGE);
    }
}
