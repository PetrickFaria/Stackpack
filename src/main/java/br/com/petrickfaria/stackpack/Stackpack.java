package br.com.petrickfaria.stackpack;

import br.com.petrickfaria.stackpack.backpack.BackpackNetwork;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import br.com.petrickfaria.stackpack.sort.SortConfig;
import br.com.petrickfaria.stackpack.sort.SortNetwork;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Stackpack.ID)
public final class Stackpack {
    public static final String ID = "stackpack";

    public Stackpack() {
        BackpackNetwork.register();
        SortNetwork.register();
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, SortConfig.SPEC);
        Backpacks.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
