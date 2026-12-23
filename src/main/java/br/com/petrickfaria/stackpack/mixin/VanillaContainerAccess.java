package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.PhysicalContainerAccess;
import net.minecraft.world.Container;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = VanillaContainerWrapper.class, remap = false)
interface VanillaContainerAccess extends PhysicalContainerAccess {
    @Override
    @Accessor("container")
    Container stackpack$container();
}
