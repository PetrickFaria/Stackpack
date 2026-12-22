package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.gametest.ForgeGameTestHooks;
import net.minecraftforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Consumer;

public final class StackpackGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
        DeferredRegister.create(Registries.TEST_FUNCTION, Stackpack.ID);

    private StackpackGameTests() {}

    public static void register(BusGroup bus) {
        for (Class<?> suite : List.of(BackpackEquipmentGameTests.class, BackpackRecipeGameTests.class,
            EmergencyStorageGameTests.class, ExternalInventoryGameTests.class, ForgeStorageGameTests.class,
            InventoryInteractionGameTests.class, InventoryProfilesGameTests.class, InventorySortGameTests.class,
            PersistenceGameTests.class, LegacyWorldGameTests.class, StackingGameTests.class, VanillaCompatibilityGameTests.class,
            ArcaneSortGameTests.class)) {
            ForgeGameTestHooks.gatherTests(suite, null)
                .forEach((id, test) -> FUNCTIONS.register(id.getPath(), test::consumer));
        }
        FUNCTIONS.register(bus);
    }
}
