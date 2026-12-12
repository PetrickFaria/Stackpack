package br.com.petrickfaria.stackpack.compat;

import net.minecraftforge.fml.loading.LoadingModList;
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
        LoadingModList mods = LoadingModList.get();
        if (mods == null) {
            return false;
        }
        // The planner uses internal Kotlin methods. Enable the adapter for the release they were verified against.
        return mods.getMods().stream().anyMatch(mod -> mod.getModId().equals("inventoryprofilesnext")
            && mod.getVersion().toString().equals("1.10.20"));
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
    @Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
