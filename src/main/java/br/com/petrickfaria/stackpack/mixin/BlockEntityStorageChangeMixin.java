package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.backpack.StorageBackpackEvents;
import br.com.petrickfaria.stackpack.stack.ExternalStorageEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntity.class)
abstract class BlockEntityStorageChangeMixin {
    @Inject(method = "setChanged()V", at = @At("TAIL"))
    private void stackpack$scheduleStorageUnpack(CallbackInfo callback) {
        var block = (BlockEntity) (Object) this;
        StorageBackpackEvents.storageChanged(block);
        ExternalStorageEvents.changed(block);
    }

    @Inject(method = "setLevel", at = @At("TAIL"))
    private void stackpack$scheduleLegacyStorage(Level level, CallbackInfo callback) {
        ExternalStorageEvents.changed((BlockEntity) (Object) this);
    }
}
