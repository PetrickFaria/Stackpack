package br.com.petrickfaria.stackpack.backpack;

import net.minecraft.world.item.Item;

public final class BackpackItem extends Item {
    private final int capacity;

    BackpackItem(int capacity, Properties properties) {
        super(properties.stacksTo(1));
        this.capacity = capacity;
    }

    public int capacity() {
        return capacity;
    }
}
