package br.com.petrickfaria.stackpack.mixin.compat;

import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedcore.client.gui.SettingsTabControl", remap = false)
public interface SophisticatedSettingsTabBounds {
    @Invoker("getTabRectangles")
    List<Rect2i> stackpack$getTabRectangles();
}
