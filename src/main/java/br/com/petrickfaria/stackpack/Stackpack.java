package br.com.petrickfaria.stackpack;

import br.com.petrickfaria.stackpack.backpack.Backpacks;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Stackpack.ID)
public final class Stackpack {
    public static final String ID = "stackpack";

    public Stackpack() {
        Backpacks.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
