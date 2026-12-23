package br.com.petrickfaria.stackpack;

import br.com.petrickfaria.stackpack.backpack.BackpackNetwork;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import br.com.petrickfaria.stackpack.compat.JeiGiveRequest;
import br.com.petrickfaria.stackpack.gametest.ForgeStorageGameTests;
import br.com.petrickfaria.stackpack.gametest.StackpackGameTests;
import br.com.petrickfaria.stackpack.sort.SortConfig;
import br.com.petrickfaria.stackpack.sort.SortNetwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(Stackpack.ID)
public final class Stackpack {
    public static final String ID = "stackpack";

    public Stackpack(IEventBus modBus, ModContainer container) {
        modBus.addListener(BackpackNetwork::register);
        modBus.addListener(JeiGiveRequest::register);
        modBus.addListener(SortNetwork::register);
        modBus.addListener(ForgeStorageGameTests::registerTestCapabilities);
        container.registerConfig(ModConfig.Type.CLIENT, SortConfig.SPEC);
        Backpacks.register(modBus);
        StackpackGameTests.register(modBus);
    }
}
