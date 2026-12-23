package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.client.JeiCursorInput;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.gui.input.IClickableIngredientInternal;
import mezz.jei.gui.input.handlers.IngredientCommands;
import mezz.jei.gui.util.GiveAmount;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

@Mixin(value = IngredientCommands.class, remap = false)
abstract class JeiIngredientCommandsMixin {
    @WrapOperation(method = {"prepareGiveIngredientAction", "prepareGiveIngredientToInventoryAction"},
        at = @At(value = "INVOKE", target = "Lmezz/jei/gui/input/handlers/IngredientCommands;prepareGiveAction"
            + "(Ljava/util/stream/Stream;Ljava/util/function/Consumer;)Ljava/util/Optional;"))
    private Optional<IInputInteraction> stackpack$giveShiftStack(IngredientCommands commands,
        Stream<IClickableIngredientInternal<?>> ingredients, Consumer<ItemStack> original,
        Operation<Optional<IInputInteraction>> prepare, @Local(argsOnly = true) UserInput input,
        @Local(argsOnly = true) GiveAmount amount) {
        if (amount == GiveAmount.MAX && JeiCursorInput.handles(input)) {
            return prepare.call(commands, ingredients, (Consumer<ItemStack>) JeiCursorInput::give);
        }
        return prepare.call(commands, ingredients, original);
    }
}
