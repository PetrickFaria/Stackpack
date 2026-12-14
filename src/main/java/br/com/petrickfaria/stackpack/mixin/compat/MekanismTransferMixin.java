package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.stack.QuickMoveRemainder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "mekanism.common.inventory.container.MekanismContainer", remap = false)
abstract class MekanismTransferMixin implements QuickMoveRemainder {}
