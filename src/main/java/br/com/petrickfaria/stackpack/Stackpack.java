package br.com.petrickfaria.stackpack;

import br.com.petrickfaria.stackpack.backpack.BackpackNetwork;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import br.com.petrickfaria.stackpack.gametest.StackpackGameTests;
import br.com.petrickfaria.stackpack.sort.SortConfig;
import br.com.petrickfaria.stackpack.sort.SortNetwork;
import br.com.petrickfaria.stackpack.client.StackpackClientEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Stackpack.ID)
public final class Stackpack {
    public static final String ID = "stackpack";

    public Stackpack(FMLJavaModLoadingContext context) {
        BackpackNetwork.register();
        SortNetwork.register();
        context.registerConfig(ModConfig.Type.CLIENT, SortConfig.SPEC);
        Backpacks.register(context.getModBusGroup());
        StackpackGameTests.register(context.getModBusGroup());
        if (FMLEnvironment.dist == Dist.CLIENT) {
            StackpackClientEvents.register();
        }
    }
}
