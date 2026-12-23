package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import br.com.petrickfaria.stackpack.backpack.Backpacks;
import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.TagValueInput;

public final class LegacyWorldGameTests {
    private static final int LEGACY_VERSION = 3120;

    private LegacyWorldGameTests() {}

    public static void migratesLegacyPlayer(GameTestHelper helper) {
        CompoundTag savedPlayer = new CompoundTag();
        var dirt = legacyStack("minecraft:dirt", 150);
        dirt.putByte("Slot", (byte) 0);
        var paper = legacyStack("minecraft:paper", 127);
        paper.putByte("Slot", (byte) 1);
        savedPlayer.put("Inventory", list(dirt, paper));
        var stones = legacyStack("minecraft:stone", 128);
        stones.putByte("Slot", (byte) 0);
        savedPlayer.put("EnderItems", list(stones));
        savedPlayer.put("StackpackBackpack", legacyBackpack(legacyStack("minecraft:ender_pearl", 140)));

        CompoundTag fixed = DataFixTypes.PLAYER.updateToCurrentVersion(DataFixers.getDataFixer(), savedPlayer, LEGACY_VERSION);
        helper.assertTrue(fixed.getListOrEmpty("Inventory").getCompoundOrEmpty(0).getIntOr("count", 0) == 150,
            "Vanilla's converted NBT must hold the exact count even before the persistent codec reads it");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.load(TagValueInput.create(ProblemReporter.DISCARDING, player.registryAccess(), fixed));
        Player reloaded = helper.makeMockPlayer(GameType.SURVIVAL);
        GameTestSupport.copyPlayerData(player, reloaded);
        ItemStack backpack = BackpackWearer.equipment(reloaded).getItem(0);
        helper.assertTrue(reloaded.getInventory().getItem(0).getCount() == 150
            && reloaded.getInventory().getItem(1).getCount() == 127
            && reloaded.getEnderChestInventory().getItem(0).getCount() == 128,
            "Inventory and Ender chest must preserve counts on both sides of the signed byte limit");
        helper.assertTrue(backpack.is(Backpacks.NETHERITE.get()) && EmergencyStorage.count(backpack) == 140
            && GameTestSupport.payload(backpack).getFirst().is(Items.ENDER_PEARL),
            "The equipped backpack and its legacy payload must survive a save and reload");
        var ender = reloaded.getEnderChestInventory();
        EmergencyStorage.normalizeLegacyContainer(ender);
        helper.assertTrue(ender.getItem(0).getCount() == 50 && ender.getItem(1).getCount() == 50
            && ender.getItem(2).getCount() == 28, "Opening the Ender chest must conserve items while splitting at 50");
        helper.succeed();
    }

    public static void migratesLegacyBackpackOnDisk(GameTestHelper helper) {
        var sword = legacyStack("minecraft:diamond_sword", 1);
        var enchantment = new CompoundTag();
        enchantment.putString("id", "minecraft:sharpness");
        enchantment.putShort("lvl", (short) 3);
        var swordData = new CompoundTag();
        swordData.putInt("Damage", 12);
        swordData.put("Enchantments", list(enchantment));
        var display = new CompoundTag();
        display.putString("Name", "{\"text\":\"Legacy sword\"}");
        swordData.put("display", display);
        sword.put("tag", swordData);
        var itemEntity = new CompoundTag();
        itemEntity.putString("id", "minecraft:item");
        itemEntity.put("Item", legacyBackpack(legacyStack("minecraft:dirt", 150), sword));
        var entities = new CompoundTag();
        entities.put("Entities", list(itemEntity));

        CompoundTag fixed = DataFixTypes.ENTITY_CHUNK.updateToCurrentVersion(DataFixers.getDataFixer(), entities, LEGACY_VERSION);
        CompoundTag diskItem = fixed.getListOrEmpty("Entities").getCompoundOrEmpty(0).getCompoundOrEmpty("Item");
        // A backpack can acquire new reserves while its older payload awaits an unavailable mod.
        diskItem.getCompoundOrEmpty("components").put("stackpack:emergency_items",
            list(GameTestSupport.saveStack(helper, new ItemStack(Items.GRAVEL, 3))));
        ItemStack backpack = GameTestSupport.loadStack(helper, diskItem);
        var savedAgain = GameTestSupport.saveStack(helper, backpack);
        ItemStack reloaded = GameTestSupport.loadStack(helper, savedAgain);
        var payload = GameTestSupport.payload(reloaded);
        helper.assertTrue(EmergencyStorage.count(reloaded) == 154 && payload.size() == 3
            && payload.get(0).is(Items.GRAVEL) && payload.get(0).getCount() == 3
            && payload.get(1).getCount() == 150 && payload.get(2).getDamageValue() == 12
            && payload.get(2).getHoverName().getString().equals("Legacy sword") && payload.get(2).isEnchanted(),
            "Converted emergency items must preserve counts, name, enchantments and durability without duplication");
        helper.assertTrue(GameTestSupport.marker(reloaded, "note").equals("keep me")
            && !reloaded.get(DataComponents.CUSTOM_DATA).copyTag().contains("StackpackEmergencyItems"),
            "Migration must retain unrelated custom data and replace the source payload exactly once");
        helper.succeed();
    }

    public static void keepsUnreadableLegacyPayload(GameTestHelper helper) {
        var raw = legacyBackpack(legacyStack("minecraft:dirt", 150), legacyStack("unavailable_mod:lost_item", 1));
        ItemStack first = GameTestSupport.loadStack(helper, raw);
        ItemStack reloaded = GameTestSupport.loadStack(helper, GameTestSupport.saveStack(helper, first));
        var custom = reloaded.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        helper.assertTrue(GameTestSupport.payload(reloaded).isEmpty()
            && custom.getListOrEmpty("StackpackEmergencyItems").equals(raw.getCompoundOrEmpty("tag").getListOrEmpty("StackpackEmergencyItems")),
            "A missing item must keep the complete source list, including counts of the known entries");

        Player creative = helper.makeMockPlayer(GameType.CREATIVE);
        creative.getAbilities().instabuild = true;
        creative.getInventory().setItem(0, reloaded);
        creative.inventoryMenu.clicked(36, 2, ClickType.CLONE, creative);
        ItemStack clone = creative.inventoryMenu.getCarried();
        var cloneData = clone.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        helper.assertTrue(clone.is(reloaded.getItem()) && GameTestSupport.marker(clone, "note").equals("keep me")
            && !cloneData.contains("StackpackEmergencyItems") && !cloneData.contains("StackpackEmergencyCount")
            && reloaded.get(DataComponents.CUSTOM_DATA).copyTag().equals(custom),
            "A creative copy cannot duplicate unresolved items or remove them from the original backpack");
        helper.succeed();
    }

    public static void migratesLegacyForgeRecoveryOnce(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        var saved = new CompoundTag();
        saved.put("StackpackBackpack", GameTestSupport.saveStack(helper, new ItemStack(Backpacks.NETHERITE.get())));
        var persisted = new CompoundTag();
        persisted.put("StackpackLegacyRecovery", list(legacyStack("minecraft:dirt", 150)));
        var forgeData = new CompoundTag();
        forgeData.put("PlayerPersisted", persisted);
        saved.put("ForgeData", forgeData);
        player.load(TagValueInput.create(ProblemReporter.DISCARDING, player.registryAccess(), saved));
        persisted = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        helper.assertTrue(persisted.contains("StackpackLegacyRecovery"), "NeoForge must read Stackpack's pending Forge recovery");
        EmergencyStorage.recoverLegacy(player, true);
        Player reloaded = helper.makeMockPlayer(GameType.SURVIVAL);
        GameTestSupport.copyPlayerData(player, reloaded);
        EmergencyStorage.recoverLegacy(reloaded, false);
        helper.assertTrue(!reloaded.getPersistentData().getCompoundOrEmpty("PlayerPersisted").contains("StackpackLegacyRecovery")
            && reloaded.getInventory().getItem(0).getCount() == 150 && reloaded.getInventory().getItem(1).isEmpty(),
            "Forge's old overflow must be granted exactly once, including after a save and reload");

        var unavailable = list(legacyStack("minecraft:stone", 128), legacyStack("unavailable_mod:lost_item", 1));
        persisted.put("StackpackLegacyRecovery", unavailable);
        EmergencyStorage.recoverLegacy(player, false);
        helper.assertTrue(persisted.getListOrEmpty("StackpackLegacyRecovery").equals(unavailable)
            && player.getInventory().getItem(1).isEmpty(), "An unreadable overflow list must never grant just its known entries");
        helper.succeed();
    }

    private static CompoundTag legacyBackpack(CompoundTag... items) {
        CompoundTag contents = new CompoundTag();
        contents.put("StackpackEmergencyItems", list(items));
        contents.putLong("StackpackEmergencyCount", 2);
        contents.putString("note", "keep me");
        CompoundTag backpack = legacyStack("stackpack:netherite_backpack", 1);
        backpack.put("tag", contents);
        return backpack;
    }

    private static CompoundTag legacyStack(String id, int count) {
        var stack = new CompoundTag();
        stack.putString("id", id);
        stack.putByte("Count", (byte) Math.min(count, Byte.MAX_VALUE));
        if (count > Byte.MAX_VALUE) {
            stack.putInt("StackpackCount", count);
        }
        return stack;
    }

    private static ListTag list(CompoundTag... items) {
        ListTag list = new ListTag();
        for (CompoundTag item : items) {
            list.add(item);
        }
        return list;
    }
}
