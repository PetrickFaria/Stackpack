package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public final class StorageProductionGameTests {
    private StorageProductionGameTests() {}

    public static void completeSmeltingBatchOrKeepIngredient(GameTestHelper helper) throws ReflectiveOperationException {
        var recipe = new SmeltingRecipe("", CookingBookCategory.MISC, Ingredient.of(Items.RAW_IRON),
            new ItemStack(Items.IRON_INGOT, 3), 0, 1);
        var holder = new RecipeHolder<>(ResourceKey.create(Registries.RECIPE,
            Identifier.fromNamespaceAndPath(Stackpack.ID, "test_batch")), recipe);
        var burn = AbstractFurnaceBlockEntity.class.getDeclaredMethod("burn", RegistryAccess.class, RecipeHolder.class,
            SingleRecipeInput.class, NonNullList.class, int.class);
        burn.setAccessible(true);
        var items = NonNullList.withSize(3, ItemStack.EMPTY);
        items.set(0, new ItemStack(Items.RAW_IRON, 2));
        items.set(2, new ItemStack(Items.IRON_INGOT, 48));
        var input = new SingleRecipeInput(items.get(0));
        var registries = helper.getLevel().registryAccess();
        require(helper, !(boolean) burn.invoke(null, registries, holder, input, items, 50)
            && items.get(2).getCount() == 48 && items.get(0).getCount() == 2,
            "Two free places must not consume an ingredient for a batch of three");
        items.get(2).shrink(1);
        require(helper, (boolean) burn.invoke(null, registries, holder, input, items, 50)
            && items.get(2).getCount() == 50 && items.get(0).getCount() == 1,
            "Freeing a third place must permit one complete batch");
        helper.succeed();
    }

    public static void crafterWaitsForCompleteOutput(GameTestHelper helper) {
        BlockPos origin = new BlockPos(1, 1, 1);
        BlockPos power = origin.west();
        helper.setBlock(origin.east(), Blocks.CHEST);
        helper.setBlock(origin, Blocks.CRAFTER.defaultBlockState().setValue(BlockStateProperties.ORIENTATION, FrontAndTop.EAST_UP));
        Container chest = helper.getBlockEntity(origin.east(), ChestBlockEntity.class);
        var crafter = helper.getBlockEntity(origin, CrafterBlockEntity.class);
        crafter.setItem(0, new ItemStack(Items.OAK_LOG, 2));
        chest.setItem(0, new ItemStack(Items.OAK_PLANKS, 49));
        chest.setItem(1, new ItemStack(Items.OAK_PLANKS, 48));
        for (int slot = 2; slot < chest.getContainerSize(); slot++) {
            chest.setItem(slot, new ItemStack(Items.STONE, 50));
        }
        helper.setBlock(power, Blocks.REDSTONE_BLOCK);
        helper.runAtTickTime(10, () -> {
            require(helper, crafter.getItem(0).getCount() == 2 && chest.getItem(0).getCount() == 49
                && chest.getItem(1).getCount() == 48, "Insufficient output space must roll back the entire craft");
            helper.setBlock(power, Blocks.AIR);
            chest.removeItem(1, 1);
        });
        helper.runAtTickTime(34, () -> {
            require(helper, crafter.getItem(0).getCount() == 1 && chest.getItem(0).getCount() == 50
                && chest.getItem(1).getCount() == 50, "The pending pulse must retry and deposit all four planks across two slots");
            helper.succeed();
        });
    }

    public static void crafterReservesRoomForRecipeRemainders(GameTestHelper helper) {
        BlockPos origin = new BlockPos(1, 1, 1);
        helper.setBlock(origin.east(), Blocks.CHEST);
        helper.setBlock(origin, Blocks.CRAFTER.defaultBlockState().setValue(BlockStateProperties.ORIENTATION, FrontAndTop.EAST_UP));
        Container chest = helper.getBlockEntity(origin.east(), ChestBlockEntity.class);
        var crafter = helper.getBlockEntity(origin, CrafterBlockEntity.class);
        var ingredients = new ItemStack[] {
            new ItemStack(Items.MILK_BUCKET), new ItemStack(Items.MILK_BUCKET), new ItemStack(Items.MILK_BUCKET),
            new ItemStack(Items.SUGAR), new ItemStack(Items.EGG), new ItemStack(Items.SUGAR),
            new ItemStack(Items.WHEAT), new ItemStack(Items.WHEAT), new ItemStack(Items.WHEAT)
        };
        for (int slot = 0; slot < ingredients.length; slot++) {
            crafter.setItem(slot, ingredients[slot]);
        }
        chest.setItem(1, new ItemStack(Items.BUCKET, 48));
        for (int slot = 2; slot < chest.getContainerSize(); slot++) {
            chest.setItem(slot, new ItemStack(Items.STONE, 50));
        }
        helper.setBlock(origin.west(), Blocks.REDSTONE_BLOCK);
        helper.runAtTickTime(10, () -> {
            require(helper, !crafter.getItem(0).isEmpty() && !crafter.getItem(8).isEmpty()
                && chest.getItem(0).isEmpty() && chest.getItem(1).getCount() == 48,
                "Space for the cake and two of the three buckets cannot commit any part of the recipe");
            chest.removeItem(1, 1);
        });
        helper.runAtTickTime(34, () -> {
            require(helper, crafter.isEmpty() && chest.getItem(0).is(Items.CAKE) && chest.getItem(1).getCount() == 50,
                "A retry must deposit both the cake and all three buckets before consuming the ingredients");
            helper.succeed();
        });
    }

    public static void transactionLimitsModdedCapacityOverrides(GameTestHelper helper) {
        var storage = new ItemStacksResourceHandler(2) {
            @Override
            protected int getCapacity(int index, ItemResource resource) {
                return index == 0 ? 250 : 2;
            }

            @Override
            public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
                return super.insert(index, resource, amount, transaction);
            }
        };
        var item = ItemResource.of(new ItemStack(Items.IRON_INGOT));
        require(helper, storage.getCapacityAsLong(0, item) == 50 && storage.getCapacityAsLong(1, item) == 2,
            "Capacity queries must keep lower limits and cap larger overrides");
        try (var transaction = Transaction.openRoot()) {
            require(helper, storage.insert(item, 120, transaction) == 52, "Only 50 plus the specialized two may enter");
        }
        require(helper, storage.getAmountAsLong(0) == 0 && storage.getAmountAsLong(1) == 0,
            "A simulation must leave storage unchanged");
        try (var transaction = Transaction.openRoot()) {
            require(helper, storage.insert(item, 120, transaction) == 52, "Commit must accept the simulated amount");
            transaction.commit();
        }
        require(helper, storage.getAmountAsLong(0) == 50 && storage.getAmountAsLong(1) == 2,
            "Only the accepted amounts may persist");

        var registries = helper.getLevel().registryAccess();
        var saved = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        new ItemStacksResourceHandler(NonNullList.of(ItemStack.EMPTY, item.toStack(85), item.toStack(45), ItemStack.EMPTY))
            .serialize(saved);
        var reloaded = new ItemStacksResourceHandler(3);
        reloaded.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, registries, saved.buildResult()));
        require(helper, reloaded.getAmountAsLong(0) == 50 && reloaded.getAmountAsLong(1) == 50
            && reloaded.getAmountAsLong(2) == 30, "Stock NeoForge storage must recover its complete saved overflow");
        helper.succeed();
    }

    public static void externalLegacyRecoveryConservesItems(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.CHEST);
        var chest = helper.getBlockEntity(pos, ChestBlockEntity.class);
        var legacy = new ItemStack(Items.IRON_INGOT, 75);
        GameTestSupport.putMarker(legacy, "legacy", "storage test");
        chest.setItem(0, legacy.copy());
        for (int slot = 1; slot < chest.getContainerSize(); slot++) {
            chest.setItem(slot, new ItemStack(Items.STONE, 50));
        }
        var item = ItemResource.of(legacy);
        var handler = VanillaContainerWrapper.of(chest);
        try (var transaction = Transaction.openRoot()) {
            require(helper, handler.extract(0, item, 5, transaction) == 5 && chest.getItem(0).getCount() == 70,
                "A simulated extraction must not truncate the saved count");
        }
        require(helper, chest.getItem(0).getCount() == 75, "Rollback must restore the entire stack");
        var registries = helper.getLevel().registryAccess();
        var save = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        var list = save.list("Inventory", ItemStack.CODEC);
        list.add(legacy);
        list.add(new ItemStack(Items.STONE, 50));
        var reloaded = new SimpleContainer(2);
        reloaded.fromItemList(TagValueInput.create(ProblemReporter.DISCARDING, registries, save.buildResult())
            .listOrEmpty("Inventory", ItemStack.CODEC));
        require(helper, reloaded.getItem(0).getCount() == 75, "A full saved entity inventory must retain all excess");
        require(helper, reloaded.addItem(legacy.copyWithCount(1)).getCount() == 1, "New insertions cannot grow saved excess");
        helper.runAtTickTime(5, () -> {
            require(helper, chest.getItem(0).getCount() == 75, "A full block inventory must retain all excess");
            chest.removeItem(1, 50);
        });
        helper.runAtTickTime(10, () -> {
            require(helper, chest.getItem(0).getCount() == 50 && chest.getItem(1).getCount() == 25
                && ItemStack.isSameItemSameComponents(chest.getItem(1), legacy), "Freed storage must receive the exact tagged excess");
            helper.succeed();
        });
    }

    private static void require(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
