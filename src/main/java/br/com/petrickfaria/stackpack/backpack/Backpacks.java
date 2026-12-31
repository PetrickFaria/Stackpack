package br.com.petrickfaria.stackpack.backpack;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;

public final class Backpacks {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Stackpack.ID);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPES =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, Stackpack.ID);

    private static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Stackpack.ID);

    private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
        DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Stackpack.ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ItemStack>>> EMERGENCY_ITEMS =
        COMPONENTS.register("emergency_items", () -> DataComponentType.<List<ItemStack>>builder()
            .persistent(Codec.lazyInitialized(() -> ItemStack.CODEC.listOf()))
            .networkSynchronized(StreamCodec.of((buffer, contents) -> {}, buffer -> List.of()))
            .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> EMERGENCY_COUNT =
        COMPONENTS.register("emergency_count", () -> DataComponentType.<Long>builder()
            .persistent(Codec.LONG)
            .networkSynchronized(ByteBufCodecs.VAR_LONG)
            .build());

    public static final DeferredHolder<Item, BackpackItem> LEATHER = register("leather_backpack", 25, new Item.Properties());
    public static final DeferredHolder<Item, BackpackItem> COPPER = register("copper_backpack", 50, new Item.Properties());
    public static final DeferredHolder<Item, BackpackItem> IRON = register("iron_backpack", 75, new Item.Properties());
    public static final DeferredHolder<Item, BackpackItem> GOLD = register("gold_backpack", 100, new Item.Properties());
    public static final DeferredHolder<Item, BackpackItem> EMERALD = register("emerald_backpack", 125, new Item.Properties());
    public static final DeferredHolder<Item, BackpackItem> DIAMOND = register("diamond_backpack", 150, new Item.Properties());
    public static final DeferredHolder<Item, BackpackItem> NETHERITE =
        register("netherite_backpack", StackLimits.MAXIMUM, new Item.Properties().fireResistant());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register(Stackpack.ID, () ->
        CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + Stackpack.ID))
            .icon(() -> new ItemStack(LEATHER.get()))
            .displayItems((parameters, output) -> {
                output.accept(LEATHER.get());
                output.accept(COPPER.get());
                output.accept(IRON.get());
                output.accept(GOLD.get());
                output.accept(EMERALD.get());
                output.accept(DIAMOND.get());
                output.accept(NETHERITE.get());
            })
            .build());

    static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BackpackUpgradeRecipe>> UPGRADE =
        RECIPES.register("backpack_upgrade", () -> BackpackUpgradeRecipe.SERIALIZER);

    private Backpacks() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        RECIPES.register(bus);
        TABS.register(bus);
        COMPONENTS.register(bus);
    }

    private static DeferredHolder<Item, BackpackItem> register(String id, int capacity, Item.Properties properties) {
        return ITEMS.register(id, () -> new BackpackItem(capacity, properties.setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Stackpack.ID, id)))));
    }
}
