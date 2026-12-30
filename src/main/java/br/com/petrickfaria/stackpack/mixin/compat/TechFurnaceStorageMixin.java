package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import br.com.petrickfaria.stackpack.stack.StorageOverflow;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(targets = "br.com.petrick.fornalhastech.blockentity.TechFurnaceEntity", remap = false)
abstract class TechFurnaceStorageMixin {
    @Shadow public abstract int storageSlots(int group);
    @Shadow public abstract boolean isGenerating();

    @Inject(method = "normalizeSpecialStacks", at = @At("HEAD"))
    private void stackpack$redistributeWithinBanks(CallbackInfo callback) {
        var block = (BlockEntity) (Object) this;
        var storage = (WorldlyContainer) (Object) this;
        if (!(block.getLevel() instanceof ServerLevel) || !StorageOverflow.hasExcess(storage)) {
            return;
        }
        boolean changed = StorageOverflow.redistribute(storage, storage.getSlotsForFace(Direction.UP), storage::canPlaceItem);
        changed |= StorageOverflow.redistribute(storage, storage.getSlotsForFace(Direction.NORTH), storage::canPlaceItem);
        if (!isGenerating()) {
            // The downward face lists the output bank first, followed by empty or water buckets from fuel.
            int[] downward = storage.getSlotsForFace(Direction.DOWN);
            int[] outputs = Arrays.copyOf(downward, Math.min(storageSlots(2), downward.length));
            changed |= StorageOverflow.redistribute(storage, outputs, (slot, item) -> true);
        }
        if (changed) {
            block.setChanged();
        }
    }

    @WrapWithCondition(method = "setItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;setCount(I)V"))
    private boolean stackpack$preserveLegacyCount(ItemStack stack, int count) {
        return stack.getCount() <= StackLimits.STORAGE;
    }
}
