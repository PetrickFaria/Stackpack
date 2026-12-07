package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractFurnaceBlockEntity.class)
abstract class FurnaceOutputLimitMixin {
    @Redirect(method = "canBurn", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/crafting/Recipe;assemble(Lnet/minecraft/world/Container;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack stackpack$fitNewResult(Recipe<Container> recipe, Container container) {
        ItemStack result = recipe.assemble(container);
        return result.getCount() <= StackLimits.forContainer(result, container) ? result : ItemStack.EMPTY;
    }

    @Redirect(method = "canBurn", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private int stackpack$limitCookingResult(ItemStack stack, Recipe<?> recipe, NonNullList<ItemStack> items,
                                             int containerLimit) {
        return StackLimits.forItem(stack.getMaxStackSize(), containerLimit);
    }

    @Redirect(method = "canBurn", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;sameItem(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean stackpack$compareCookingTags(ItemStack existing, ItemStack result) {
        return ItemStack.isSameItemSameTags(existing, result);
    }
}
