package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import br.com.petrickfaria.stackpack.stack.StackpackStorage;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({
    BaseContainerBlockEntity.class,
    AbstractMinecartContainer.class,
    CompoundContainer.class,
    PlayerEnderChestContainer.class
})
abstract class StorageMixin implements Container, StackpackStorage {
    @Override
    public int getMaxStackSize() {
        return StackLimits.STORAGE;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return StackLimits.forItem(stack.getMaxStackSize(), getMaxStackSize());
    }
}
