package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.client.access.SophisticatedWidgetBounds;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedcore.client.gui.controls.WidgetBase", remap = false)
abstract class SophisticatedWidgetBoundsMixin implements SophisticatedWidgetBounds {
    @Shadow private boolean visible;
    @Shadow @Final protected int x;
    @Shadow @Final protected int y;
    @Shadow public abstract int getWidth();
    @Shadow public abstract int getHeight();

    @Override public boolean stackpack$isVisible() { return visible; }
    @Override public int stackpack$x() { return x; }
    @Override public int stackpack$y() { return y; }
    @Override public int stackpack$width() { return getWidth(); }
    @Override public int stackpack$height() { return getHeight(); }
}
