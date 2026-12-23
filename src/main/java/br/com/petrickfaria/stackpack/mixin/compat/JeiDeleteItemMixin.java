package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.client.JeiCursorInput;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.gui.input.handlers.DeleteItemInputHandler;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(value = DeleteItemInputHandler.class, remap = false)
abstract class JeiDeleteItemMixin {
    @Inject(method = "beginInput", at = @At("HEAD"), cancellable = true)
    private void stackpack$preserveShiftCursor(Screen screen, UserInput input, IInternalKeyMappings keys,
                                             CallbackInfoReturnable<Optional<IInputInteraction>> result) {
        if (JeiCursorInput.handles(input)
            && (input.is(keys.getCheatItemStack()) || input.is(keys.getCheatItemStackToInventory()))) {
            result.setReturnValue(Optional.empty());
        }
    }
}
