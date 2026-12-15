package br.com.petrickfaria.stackpack.mixin.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedcore.client.gui.controls.WidgetBase", remap = false)
public interface SophisticatedWidgetBounds {
    @Accessor("visible") boolean stackpack$isVisible();
    @Accessor("x") int stackpack$x();
    @Accessor("y") int stackpack$y();
    @Accessor("width") int stackpack$width();
    @Accessor("height") int stackpack$height();
}
