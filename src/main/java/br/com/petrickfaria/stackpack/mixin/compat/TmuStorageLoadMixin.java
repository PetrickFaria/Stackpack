package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.stack.StorageOverflow;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "io.github.petrickfaria.tmu.TmuAccount", remap = false)
abstract class TmuStorageLoadMixin {
    @Shadow @Final private SimpleContainer output;

    @Inject(method = "load(Lnet/minecraft/world/level/storage/ValueInput;)V", at = @At("TAIL"))
    private void stackpack$redistributeSavedOutput(ValueInput input, CallbackInfo callback) {
        if (StorageOverflow.redistribute(output)) {
            output.setChanged();
        }
    }
}
