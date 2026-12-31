package br.com.petrickfaria.stackpack.gametest;

import br.com.petrickfaria.stackpack.Stackpack;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Consumer;
import java.io.IOException;

public final class StackpackGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
        DeferredRegister.create(Registries.TEST_FUNCTION, Stackpack.ID);

    private StackpackGameTests() {}

    public static void register(IEventBus bus) {
        register("all_local_tiers_sort_beyond_the_viewport", ArcaneSortGameTests::allLocalTiersSortBeyondTheViewport);
        register("ender_channels_sort_by_owner_and_selection", ArcaneSortGameTests::enderChannelsSortByOwnerAndSelection);
        register("equip_and_remove_each_tier", BackpackEquipmentGameTests::equipAndRemoveEachTier);
        register("swap_and_reject_other_items", BackpackEquipmentGameTests::swapAndRejectOtherItems);
        register("equipment_persists_in_player_data", BackpackEquipmentGameTests::equipmentPersistsInPlayerData);
        register("leather", BackpackRecipeGameTests::leather);
        register("copper", BackpackRecipeGameTests::copper);
        register("iron", BackpackRecipeGameTests::iron);
        register("gold", BackpackRecipeGameTests::gold);
        register("emerald", BackpackRecipeGameTests::emerald);
        register("diamond", BackpackRecipeGameTests::diamond);
        register("netherite", BackpackRecipeGameTests::netherite);
        register("gold_removal_and_reequip", EmergencyStorageGameTests::goldRemovalAndReequip);
        register("full_inventory_direct_swap", EmergencyStorageGameTests::fullInventoryDirectSwap);
        register("reequipping_drops_only_the_remainder", EmergencyStorageGameTests::reequippingDropsOnlyTheRemainder);
        register("insertion_into_storage_preserves_remainder", EmergencyStorageGameTests::insertionIntoStoragePreservesRemainder);
        register("shift_removal_reserves_backpack_slot", EmergencyStorageGameTests::shiftRemovalReservesBackpackSlot);
        register("small_payload_empties_into_trapped_chest", EmergencyStorageGameTests::smallPayloadEmptiesIntoTrappedChest);
        register("full_chest_keeps_every_unplaced_item", EmergencyStorageGameTests::fullChestKeepsEveryUnplacedItem);
        register("double_chest_prefers_compatible_stacks_in_either_half", EmergencyStorageGameTests::doubleChestPrefersCompatibleStacksInEitherHalf);
        register("mixed_legacy_payload_empties_into_ender_chest", EmergencyStorageGameTests::mixedLegacyPayloadEmptiesIntoEnderChest);
        register("specialized_storage_keeps_rejected_payload", EmergencyStorageGameTests::specializedStorageKeepsRejectedPayload);
        register("vanilla_storage_uses_fifty_through_forge", ExternalInventoryGameTests::vanillaStorageUsesFiftyThroughForge);
        register("copper_golem_respects_destination_limit", ExternalInventoryGameTests::copperGolemRespectsDestinationLimit);
        register("brewing_and_furnace_caps_keep_their_slot_rules", ExternalInventoryGameTests::brewingAndFurnaceCapsKeepTheirSlotRules);
        register("generic_container_respects_filters_and_legacy_overfill", ExternalInventoryGameTests::genericContainerRespectsFiltersAndLegacyOverfill);
        register("generic_forge_menu_and_automation_share_limits", ExternalInventoryGameTests::genericForgeMenuAndAutomationShareLimits);
        register("standard_handler_production_waits_and_transport_conserves_items", ExternalInventoryGameTests::standardHandlerProductionWaitsAndTransportConservesItems);
        register("legacy_forge_storage_redistributes_without_losing_tags", ExternalInventoryGameTests::legacyForgeStorageRedistributesWithoutLosingTags);
        register("expanded_handler_merges_before_filling", ForgeStorageGameTests::expandedHandlerMergesBeforeFilling);
        register("handler_respects_filters_and_actual_remainder", ForgeStorageGameTests::handlerRespectsFiltersAndActualRemainder);
        register("simultaneous_insertions_persist_without_repeated_transfers", ForgeStorageGameTests::simultaneousInsertionsPersistWithoutRepeatedTransfers);
        register("unsafe_routing_and_discard_keep_the_payload", ForgeStorageGameTests::unsafeRoutingAndDiscardKeepThePayload);
        register("shift_click_into_forge_slots", ForgeStorageGameTests::shiftClickIntoForgeSlots);
        register("drag_uses_chest_capacity", InventoryInteractionGameTests::dragUsesChestCapacity);
        register("double_click_uses_wearer_capacity", InventoryInteractionGameTests::doubleClickUsesWearerCapacity);
        register("overfull_slot_does_not_move_items_out_on_insert", InventoryInteractionGameTests::overfullSlotDoesNotMoveItemsOutOnInsert);
        register("automation_wrapper_conserves_pearls", InventoryInteractionGameTests::automationWrapperConservesPearls);
        register("hopper_tick_transfers_beyond_vanilla_sixteen", InventoryInteractionGameTests::hopperTickTransfersBeyondVanillaSixteen);
        register("hotbar_and_offhand_swap_conserve_excess", InventoryInteractionGameTests::hotbarAndOffhandSwapConserveExcess);
        register("right_click_splits_and_left_click_preserves_remainder", InventoryInteractionGameTests::rightClickSplitsAndLeftClickPreservesRemainder);
        register("sort_planning_uses_each_player_tier_and_protects_special_slots", InventoryProfilesGameTests::sortPlanningUsesEachPlayerTierAndProtectsSpecialSlots);
        register("sort_planning_separates_player_and_storage_and_protects_filters", InventoryProfilesGameTests::sortPlanningSeparatesPlayerAndStorageAndProtectsFilters);
        register("all_shift_counts_use_fifty_and_keep_remainder", InventorySortGameTests::allShiftCountsUseFiftyAndKeepRemainder);
        register("shift_from_storage_uses_backpack_and_fuel_filters", InventorySortGameTests::shiftFromStorageUsesBackpackAndFuelFilters);
        register("sorts_player_at_every_capacity_and_keeps_equipment", InventorySortGameTests::sortsPlayerAtEveryCapacityAndKeepsEquipment);
        register("sorts_hotbar_only_when_requested_and_honors_locks", InventorySortGameTests::sortsHotbarOnlyWhenRequestedAndHonorsLocks);
        register("orders_different_data_stably_and_keeps_other_inventory", InventorySortGameTests::ordersDifferentDataStablyAndKeepsOtherInventory);
        register("safely_aborts_when_full_and_ignores_invalid_menus", InventorySortGameTests::safelyAbortsWhenFullAndIgnoresInvalidMenus);
        register("real_storage_menus_sort_and_machine_menus_stay_excluded", InventorySortGameTests::realStorageMenusSortAndMachineMenusStayExcluded);
        register("physical_forge_grid_sorts_when_layout_is_deferred", InventorySortGameTests::physicalForgeGridSortsWhenLayoutIsDeferred);
        register("validates_current_menu_and_serializes_two_players_and_automation", InventorySortGameTests::validatesCurrentMenuAndSerializesTwoPlayersAndAutomation);
        register("migrates_legacy_player", LegacyWorldGameTests::migratesLegacyPlayer);
        register("migrates_legacy_backpack_on_disk", LegacyWorldGameTests::migratesLegacyBackpackOnDisk);
        register("keeps_unreadable_legacy_payload", LegacyWorldGameTests::keepsUnreadableLegacyPayload);
        register("migrates_legacy_forge_recovery_once", LegacyWorldGameTests::migratesLegacyForgeRecoveryOnce);
        register("legacy_player_remainder_survives_save", PersistenceGameTests::legacyPlayerRemainderSurvivesSave);
        register("full_legacy_chest_retains_its_excess_until_space_exists", PersistenceGameTests::fullLegacyChestRetainsItsExcessUntilSpaceExists);
        register("death_drops_backpack_and_inventory_exactly_once", PersistenceGameTests::deathDropsBackpackAndInventoryExactlyOnce);
        register("keep_inventory_retains_equipped_backpack_on_clone", PersistenceGameTests::keepInventoryRetainsEquippedBackpackOnClone);
        register("disk_round_trip", StackingGameTests::diskRoundTrip);
        register("packet_round_trip", StackingGameTests::packetRoundTrip);
        register("jei_grants_current_backpack_capacity", JeiGiveGameTests::grantsCurrentBackpackCapacity);
        register("jei_grant_protects_cursor_and_honors_placement", JeiGiveGameTests::protectsCursorAndHonorsPlacement);
        register("jei_grant_preserves_item_restrictions", JeiGiveGameTests::preservesItemRestrictions);
        register("player_pickup_splits_into_ten", StackingGameTests::playerPickupSplitsIntoTen);
        register("chest_quick_move_honors_count_and_tags", StackingGameTests::chestQuickMoveHonorsCountAndTags);
        register("hopper_insertion_preserves_remainder", StackingGameTests::hopperInsertionPreservesRemainder);
        register("cooking_machines_respect_their_output_limits", VanillaCompatibilityGameTests::cookingMachinesRespectTheirOutputLimits);
        register("complete_smelting_batch_or_keep_ingredient", StorageProductionGameTests::completeSmeltingBatchOrKeepIngredient);
        register("crafter_waits_for_complete_output", StorageProductionGameTests::crafterWaitsForCompleteOutput);
        register("crafter_reserves_room_for_recipe_remainders", StorageProductionGameTests::crafterReservesRoomForRecipeRemainders);
        register("transaction_limits_modded_capacity_overrides", StorageProductionGameTests::transactionLimitsModdedCapacityOverrides);
        register("external_legacy_recovery_conserves_items", StorageProductionGameTests::externalLegacyRecoveryConservesItems);
        register("dropper_inserts_exactly_one_item", VanillaCompatibilityGameTests::dropperInsertsExactlyOneItem);
        register("merchant_trade_consumes_the_recipe_price", VanillaCompatibilityGameTests::merchantTradeConsumesTheRecipePrice);
        register("dropped_items_transfer_between_different_tiers", VanillaCompatibilityGameTests::droppedItemsTransferBetweenDifferentTiers);
        FUNCTIONS.register(bus);
    }

    private static void register(String name, TestFunction test) {
        FUNCTIONS.register(name, () -> helper -> {
            try {
                test.run(helper);
            } catch (ReflectiveOperationException | IOException exception) {
                throw new IllegalStateException("Could not execute GameTest", exception);
            }
        });
    }

    @FunctionalInterface
    private interface TestFunction {
        void run(GameTestHelper helper) throws ReflectiveOperationException, IOException;
    }
}
