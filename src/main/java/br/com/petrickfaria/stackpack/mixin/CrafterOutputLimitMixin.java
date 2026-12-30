package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(CrafterBlock.class)
abstract class CrafterOutputLimitMixin {
    @Inject(method = "dispenseFrom", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/entity/CrafterBlockEntity;setCraftingTicksRemaining(I)V"),
        cancellable = true)
    private void stackpack$craftIntoStorage(BlockState state, ServerLevel level, BlockPos origin, CallbackInfo callback,
        @Local CrafterBlockEntity crafter, @Local CraftingInput input, @Local RecipeHolder<CraftingRecipe> recipe,
        @Local ItemStack result) {
        Direction front = state.getValue(BlockStateProperties.ORIENTATION).front();
        BlockPos target = origin.relative(front);
        var destination = HopperBlockEntity.getContainerOrHandlerAt(level, target, front.getOpposite());
        if (destination.isEmpty()) {
            // An unconnected crafter still dispenses into the world.
            return;
        }

        var handler = destination.itemHandler();
        if (handler == null) {
            handler = level.getCapability(Capabilities.Item.BLOCK, target, front.getOpposite());
        }
        if (handler == null) {
            handler = destination.container() instanceof WorldlyContainer sided
                ? new WorldlyContainerWrapper(sided, front.getOpposite()) : VanillaContainerWrapper.of(destination.container());
        }

        List<ItemStack> remainders = recipe.value().getRemainingItems(input);
        boolean balanceSlots = destination.container() instanceof CrafterBlockEntity;
        if (stackpack$deliver(handler, result, remainders, balanceSlots, false)) {
            result.onCraftedBySystem(level);
            if (stackpack$deliver(handler, result, remainders, balanceSlots, true)) {
                crafter.setCraftingTicksRemaining(6);
                level.setBlock(origin, state.setValue(CrafterBlock.CRAFTING, true), 2);
                for (ItemStack ingredient : crafter.getItems()) {
                    if (!ingredient.isEmpty()) {
                        ingredient.shrink(1);
                    }
                }
                crafter.setChanged();
                callback.cancel();
                return;
            }
        }
        // Retry this pulse once there is room. Scheduled block ticks coalesce while the machine waits.
        level.scheduleTick(origin, (CrafterBlock) (Object) this, 20);
        callback.cancel();
    }

    @Unique
    private static boolean stackpack$deliver(ResourceHandler<ItemResource> destination, ItemStack result,
                                             List<ItemStack> remainders, boolean balanceSlots, boolean commit) {
        try (var transaction = Transaction.openRoot()) {
            if (!stackpack$place(destination, result, balanceSlots, transaction)) {
                return false;
            }
            for (ItemStack remainder : remainders) {
                if (!remainder.isEmpty() && !stackpack$place(destination, remainder, balanceSlots, transaction)) {
                    return false;
                }
            }
            if (commit) {
                transaction.commit();
            }
            return true;
        }
    }

    @Unique
    private static boolean stackpack$place(ResourceHandler<ItemResource> destination, ItemStack stack, boolean balanceSlots,
                                            Transaction transaction) {
        var resource = ItemResource.of(stack);
        int remaining = stack.getCount();
        int limit = StackLimits.forItem(stack.getMaxStackSize(), StackLimits.STORAGE);
        while (remaining > 0) {
            int before = remaining;
            for (int slot = 0; slot < destination.size() && remaining > 0; slot++) {
                long room = Math.min(limit, destination.getCapacityAsLong(slot, resource)) - destination.getAmountAsLong(slot);
                if (room > 0) {
                    int offered = (int) Math.min(balanceSlots ? 1 : remaining, room);
                    remaining -= destination.insert(slot, resource, offered, transaction);
                }
            }
            if (remaining == before) {
                return false;
            }
        }
        return true;
    }
}
