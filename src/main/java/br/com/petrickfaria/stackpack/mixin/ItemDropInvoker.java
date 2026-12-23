package br.com.petrickfaria.stackpack.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface ItemDropInvoker {
    @Invoker("createItemStackToDrop")
    ItemEntity stackpack$createDrop(ItemStack stack, boolean scatter, boolean retainOwnership);
}
