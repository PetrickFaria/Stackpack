package br.com.petrickfaria.stackpack.compat;

import net.neoforged.fml.loading.FMLLoader;

public final class JeiCompatibility {
    private JeiCompatibility() {}

    public static boolean supportsInstalled() {
        var mod = FMLLoader.getCurrent().getLoadingModList().getModFileById("jei");
        return mod != null && mod.getMods().stream().anyMatch(info ->
            info.getModId().equals("jei") && info.getVersion().toString().equals("27.55.0.122"));
    }
}
