package br.com.petrickfaria.stackpack.mixin.compat;

import br.com.petrickfaria.stackpack.client.access.SophisticatedSettingsTabBounds;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedcore.client.gui.SettingsTabControl", remap = false)
abstract class SophisticatedSettingsTabBoundsMixin implements SophisticatedSettingsTabBounds {
    @Shadow public abstract List<Rect2i> getTabRectangles();

    @Override
    public List<Rect2i> stackpack$getTabRectangles() {
        return getTabRectangles();
    }
}
