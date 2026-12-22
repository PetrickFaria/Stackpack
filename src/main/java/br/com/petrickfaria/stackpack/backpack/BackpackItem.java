package br.com.petrickfaria.stackpack.backpack;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public final class BackpackItem extends Item {
    private final int capacity;

    BackpackItem(int capacity, Properties properties) {
        super(properties.stacksTo(1));
        this.capacity = capacity;
    }

    public int capacity() {
        return capacity;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.stackpack.capacity", capacity));
        long stored = EmergencyStorage.count(stack);
        if (stored > 0) {
            tooltip.accept(Component.translatable("tooltip.stackpack.stored", stored));
        }
        tooltip.accept(Component.translatable("tooltip.stackpack.description"));
    }
}
