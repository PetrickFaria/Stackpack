package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.compat.JeiPermissions;
import mezz.jei.common.config.IServerConfig;
import mezz.jei.neoforge.config.ServerConfig;
import mezz.jei.neoforge.events.PermanentEventSubscriptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ServerConfig.class, remap = false)
abstract class JeiServerConfigMixin {
    @Inject(method = "register", at = @At("RETURN"))
    private static void stackpack$rememberServerConfig(PermanentEventSubscriptions subscriptions,
                                                      CallbackInfoReturnable<IServerConfig> callback) {
        JeiPermissions.useServerConfig(callback.getReturnValue());
    }
}
