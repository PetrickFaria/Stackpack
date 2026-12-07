package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackCount;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
abstract class ItemStackCountMixin {
    @Redirect(method = "save", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/nbt/CompoundTag;putByte(Ljava/lang/String;B)V"))
    private void stackpack$writeCount(CompoundTag tag, String key, byte originalCount) {
        int count = ((ItemStack) (Object) this).getCount();
        tag.putByte(key, StackCount.legacyCount(count));
        if (count > Byte.MAX_VALUE) {
            tag.putInt(StackCount.EXACT_COUNT, count);
        } else {
            tag.remove(StackCount.EXACT_COUNT);
        }
    }

    @Inject(method = "of", at = @At("RETURN"))
    private static void stackpack$readCount(CompoundTag tag, CallbackInfoReturnable<ItemStack> result) {
        ItemStack stack = result.getReturnValue();
        if (!stack.isEmpty() && tag.contains(StackCount.EXACT_COUNT, Tag.TAG_INT)) {
            stack.setCount(StackCount.fromTag(tag.getByte("Count"), tag.getInt(StackCount.EXACT_COUNT)));
        }
    }
}
