package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.backpack.StorageBackpackEvents;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntity.class)
abstract class BlockEntityStorageChangeMixin {
    @Inject(method = "setChanged()V", at = @At("TAIL"))
    private void stackpack$scheduleStorageUnpack(CallbackInfo callback) {
        StorageBackpackEvents.storageChanged((BlockEntity) (Object) this);
    }
}
