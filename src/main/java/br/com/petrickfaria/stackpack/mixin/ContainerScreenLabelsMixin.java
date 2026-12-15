package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.client.access.ContainerScreenLabels;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(AbstractContainerScreen.class)
abstract class ContainerScreenLabelsMixin implements ContainerScreenLabels {
    @Shadow protected int titleLabelX;
    @Shadow protected int titleLabelY;
    @Shadow protected int inventoryLabelX;
    @Shadow protected int inventoryLabelY;
    @Shadow @Final protected Component playerInventoryTitle;

    @Override public int stackpack$titleX() { return titleLabelX; }
    @Override public int stackpack$titleY() { return titleLabelY; }
    @Override public int stackpack$inventoryX() { return inventoryLabelX; }
    @Override public int stackpack$inventoryY() { return inventoryLabelY; }
    @Override public Component stackpack$inventoryTitle() { return playerInventoryTitle; }
}
