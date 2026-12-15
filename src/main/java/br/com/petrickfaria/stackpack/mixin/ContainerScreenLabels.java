package br.com.petrickfaria.stackpack.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenLabels {
    @Accessor("titleLabelX") int stackpack$titleX();
    @Accessor("titleLabelY") int stackpack$titleY();
    @Accessor("inventoryLabelX") int stackpack$inventoryX();
    @Accessor("inventoryLabelY") int stackpack$inventoryY();
    @Accessor("playerInventoryTitle") Component stackpack$inventoryTitle();
}
