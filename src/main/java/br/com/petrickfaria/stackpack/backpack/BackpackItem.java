package br.com.petrickfaria.stackpack.backpack;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import javax.annotation.Nullable;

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
    public CompoundTag getShareTag(ItemStack stack) {
        return EmergencyStorage.shareTag(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.stackpack.capacity", capacity));
        long stored = EmergencyStorage.count(stack);
        if (stored > 0) {
            tooltip.add(Component.translatable("tooltip.stackpack.stored", stored));
        }
        tooltip.add(Component.translatable("tooltip.stackpack.description"));
    }
}
