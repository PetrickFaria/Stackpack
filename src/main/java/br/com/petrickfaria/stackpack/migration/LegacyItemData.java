package br.com.petrickfaria.stackpack.migration;

import br.com.petrickfaria.stackpack.backpack.BackpackItem;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import br.com.petrickfaria.stackpack.stack.StackCount;
import br.com.petrickfaria.stackpack.stack.StackLimits;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class LegacyItemData {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MINECRAFT_1_19_2 = 3120;
    private static final String CONTENTS = "StackpackEmergencyItems";
    private static final String DISPLAY_COUNT = "StackpackEmergencyCount";

    private LegacyItemData() {}

    public static <T> Dynamic<T> restoreExactCount(Dynamic<T> stack) {
        int count = stack.get("count").asInt(0);
        int exactCount = stack.get(StackCount.EXACT_COUNT).asInt(0);
        return count == Byte.MAX_VALUE && exactCount > count && exactCount <= StackLimits.MAXIMUM
            ? stack.set("count", stack.createInt(exactCount)).remove(StackCount.EXACT_COUNT) : stack;
    }

    public static MapCodec<ItemStack> withLegacyDecoding(MapCodec<ItemStack> vanilla) {
        return new MapCodec<>() {
            @Override
            public <T> DataResult<ItemStack> decode(DynamicOps<T> ops, MapLike<T> input) {
                if (input.get("Count") != null || input.get(StackCount.EXACT_COUNT) != null) {
                    Dynamic<T> stack = new Dynamic<>(ops, ops.createMap(input.entries()));
                    if (input.get("count") == null && input.get("Count") != null) {
                        // Vanilla DFU does not see the equipment, emergency lists or Forge recovery data.
                        stack = DataFixers.getDataFixer().update(References.ITEM_STACK, stack, MINECRAFT_1_19_2,
                            SharedConstants.getCurrentVersion().dataVersion().version());
                        if (stack.get("count").asNumber().result().isEmpty()) {
                            return DataResult.error(() -> "Could not convert the legacy item count");
                        }
                    }
                    return ops.getMap(restoreExactCount(stack).getValue())
                        .flatMap(fixed -> vanilla.decode(ops, fixed)).map(decoded -> restoreEmergency(ops, decoded));
                }
                return vanilla.decode(ops, input).map(decoded -> restoreEmergency(ops, decoded));
            }

            @Override
            public <T> RecordBuilder<T> encode(ItemStack input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                return vanilla.encode(input, ops, prefix);
            }

            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return vanilla.keys(ops);
            }
        };
    }

    private static <T> ItemStack restoreEmergency(DynamicOps<T> ops, ItemStack backpack) {
        if (!(backpack.getItem() instanceof BackpackItem)) {
            return backpack;
        }
        CustomData customData = backpack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return backpack;
        }
        CompoundTag tag = customData.copyTag();
        if (!tag.contains(CONTENTS)) {
            return backpack;
        }

        // Commit the conversion only when every entry decodes. Keep the original data if a mod is missing.
        var decoded = ItemStack.CODEC.listOf().parse(ops, NbtOps.INSTANCE.convertTo(ops, tag.get(CONTENTS))).result();
        if (decoded.isEmpty() || decoded.get().stream().anyMatch(item -> item.isEmpty() || item.getItem() instanceof BackpackItem)) {
            LOGGER.warn("Stackpack kept the original emergency data because a legacy item could not be read");
            return backpack;
        }
        if (!decoded.get().isEmpty()) {
            List<ItemStack> items = new ArrayList<>(backpack.getOrDefault(Backpacks.EMERGENCY_ITEMS.get(), List.of()));
            items.addAll(decoded.get());
            backpack.set(Backpacks.EMERGENCY_ITEMS.get(), List.copyOf(items));
            backpack.set(Backpacks.EMERGENCY_COUNT.get(), items.stream().mapToLong(ItemStack::getCount).sum());
        }
        clearEmergencyTags(backpack, tag);
        return backpack;
    }

    public static void clearEmergencyTags(ItemStack backpack) {
        CustomData data = backpack.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            CompoundTag tag = data.copyTag();
            if (tag.contains(CONTENTS) || tag.contains(DISPLAY_COUNT)) {
                clearEmergencyTags(backpack, tag);
            }
        }
    }

    private static void clearEmergencyTags(ItemStack backpack, CompoundTag tag) {
        tag.remove(CONTENTS);
        tag.remove(DISPLAY_COUNT);
        if (tag.isEmpty()) {
            backpack.remove(DataComponents.CUSTOM_DATA);
        } else {
            backpack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
    }
}
