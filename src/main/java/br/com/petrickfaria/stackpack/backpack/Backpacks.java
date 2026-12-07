package br.com.petrickfaria.stackpack.backpack;

import br.com.petrickfaria.stackpack.Stackpack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class Backpacks {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Stackpack.ID);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPES =
        DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Stackpack.ID);

    public static final CreativeModeTab TAB = new CreativeModeTab(Stackpack.ID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(LEATHER.get());
        }
    };

    public static final RegistryObject<BackpackItem> LEATHER = register("leather_backpack", 25, new Item.Properties());
    public static final RegistryObject<BackpackItem> IRON = register("iron_backpack", 50, new Item.Properties());
    public static final RegistryObject<BackpackItem> GOLD = register("gold_backpack", 75, new Item.Properties());
    public static final RegistryObject<BackpackItem> EMERALD = register("emerald_backpack", 100, new Item.Properties());
    public static final RegistryObject<BackpackItem> DIAMOND = register("diamond_backpack", 125, new Item.Properties());
    public static final RegistryObject<BackpackItem> NETHERITE =
        register("netherite_backpack", 150, new Item.Properties().fireResistant());

    static final RegistryObject<RecipeSerializer<?>> UPGRADE =
        RECIPES.register("backpack_upgrade", BackpackUpgradeRecipe.Serializer::new);

    private Backpacks() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        RECIPES.register(bus);
    }

    private static RegistryObject<BackpackItem> register(String id, int capacity, Item.Properties properties) {
        return ITEMS.register(id, () -> new BackpackItem(capacity, properties.tab(TAB)));
    }
}
