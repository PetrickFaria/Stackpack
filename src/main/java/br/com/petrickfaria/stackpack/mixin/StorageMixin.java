package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.stack.StackLimits;
import br.com.petrickfaria.stackpack.stack.StackpackStorage;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({
    AbstractFurnaceBlockEntity.class,
    AbstractMinecartContainer.class,
    CompoundContainer.class,
    PlayerEnderChestContainer.class,
    RandomizableContainerBlockEntity.class
})
abstract class StorageMixin implements Container, StackpackStorage {
    @Override
    public int getMaxStackSize() {
        return StackLimits.STORAGE;
    }
}
