package br.com.petrickfaria.stackpack.sort;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SortConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue SHOW_BUTTON;
    public static final ForgeConfigSpec.BooleanValue INCLUDE_HOTBAR;

    static {
        var builder = new ForgeConfigSpec.Builder();
        builder.push("inventorySorting");
        SHOW_BUTTON = builder.comment("Show the Stackpack sort button on supported inventory screens.")
            .define("showButton", true);
        INCLUDE_HOTBAR = builder.comment("Include the hotbar when sorting the player inventory.")
            .define("includeHotbar", false);
        builder.pop();
        SPEC = builder.build();
    }

    private SortConfig() {}
}
