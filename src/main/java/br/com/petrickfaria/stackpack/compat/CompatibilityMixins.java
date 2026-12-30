package br.com.petrickfaria.stackpack.compat;

import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class CompatibilityMixins implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!mixinClassName.contains(".mixin.compat.")) {
            return true;
        }
        if (mixinClassName.equals("br.com.petrickfaria.stackpack.mixin.compat.ArcaneMenuSortMixin")) {
            return ArcaneSortCompatibility.supportsInstalled();
        }
        if (mixinClassName.equals("br.com.petrickfaria.stackpack.mixin.compat.ArcaneScreenSlotsMixin")) {
            return ArcaneSortCompatibility.needsSlotAlignment();
        }
        if (mixinClassName.endsWith(".ArcaneStorageLoadMixin")) {
            return installed("bausarcanos", "2.2.6");
        }
        if (mixinClassName.endsWith(".TechFurnaceStorageMixin")) {
            return installed("fornalhastech", "1.0.68");
        }
        if (mixinClassName.endsWith(".TmuStorageLoadMixin")) {
            return installed("tmu", "1.21.11-neoforge-1.0.4");
        }
        if (mixinClassName.startsWith("br.com.petrickfaria.stackpack.mixin.compat.Jei")) {
            return JeiCompatibility.supportsInstalled();
        }
        if (mixinClassName.startsWith("br.com.petrickfaria.stackpack.mixin.compat.Mekanism")) {
            return FMLLoader.getCurrent().getLoadingModList().getMods().stream().anyMatch(mod -> mod.getModId().equals("mekanism")
                && mod.getVersion().toString().equals("10.3.9"));
        }
        if (mixinClassName.startsWith("br.com.petrickfaria.stackpack.mixin.compat.Sophisticated")) {
            boolean coreSupported = FMLLoader.getCurrent().getLoadingModList().getMods().stream().anyMatch(mod -> mod.getModId().equals("sophisticatedcore")
                && mod.getVersion().toString().equals("1.19.2-0.6.4.730"));
            return coreSupported && (targetClassName.startsWith("net.p3pp3rf1y.sophisticatedcore.client.gui.")
                || FMLLoader.getCurrent().getLoadingModList().getMods().stream().anyMatch(mod -> mod.getModId().equals("sophisticatedstorage")
                    && mod.getVersion().toString().equals("1.19.2-0.9.8.1573")));
        }
        // The planner uses internal Kotlin methods. Enable the adapter for the release they were verified against.
        return FMLLoader.getCurrent().getLoadingModList().getMods().stream().anyMatch(mod -> mod.getModId().equals("inventoryprofilesnext")
            && Set.of("2.2.5", "2.2.5+fe9eeb12").contains(mod.getVersion().toString()));
    }

    private static boolean installed(String id, String version) {
        return FMLLoader.getCurrent().getLoadingModList().getMods().stream()
            .anyMatch(mod -> mod.getModId().equals(id) && mod.getVersion().toString().equals(version));
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
    @Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
