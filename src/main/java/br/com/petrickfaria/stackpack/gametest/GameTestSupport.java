package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.backpack.Backpacks;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import java.util.ArrayList;
import java.util.List;

final class GameTestSupport {
    private GameTestSupport() {}

    static void copyPlayerData(Player source, Player target) {
        var lookup = source.registryAccess();
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, lookup);
        source.saveWithoutId(output);
        target.load(TagValueInput.create(ProblemReporter.DISCARDING, lookup, output.buildResult()));
    }

    static CompoundTag saveStack(GameTestHelper helper, ItemStack stack) {
        var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
        return (CompoundTag) ItemStack.CODEC.encodeStart(ops, stack).getOrThrow();
    }

    static ItemStack loadStack(GameTestHelper helper, CompoundTag data) {
        var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
        return ItemStack.CODEC.parse(ops, data).getOrThrow();
    }

    static void putMarker(ItemStack stack, String key, String value) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(key, value));
    }

    static String marker(ItemStack stack, String key) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getStringOr(key, "");
    }

    static void setPayload(ItemStack backpack, ItemStack... items) {
        List<ItemStack> contents = new ArrayList<>();
        long count = 0;
        for (ItemStack stack : items) {
            count += stack.getCount();
            for (int remaining = stack.getCount(); remaining > 0; remaining -= StackLimits.MAXIMUM) {
                contents.add(stack.copyWithCount(Math.min(remaining, StackLimits.MAXIMUM)));
            }
        }
        backpack.set(Backpacks.EMERGENCY_ITEMS.get(), List.copyOf(contents));
        backpack.set(Backpacks.EMERGENCY_COUNT.get(), count);
    }

    static List<ItemStack> payload(ItemStack backpack) {
        return backpack.getOrDefault(Backpacks.EMERGENCY_ITEMS.get(), List.<ItemStack>of());
    }
}
