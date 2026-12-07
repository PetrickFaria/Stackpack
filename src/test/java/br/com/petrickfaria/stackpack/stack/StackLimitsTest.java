package br.com.petrickfaria.stackpack.stack;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StackLimitsTest {
    @ParameterizedTest
    @ValueSource(ints = {10, 25, 50, 75, 100, 125, 150})
    void destinationCapacityAppliesToStackableItems(int capacity) {
        assertEquals(capacity, StackLimits.forItem(64, capacity));
        assertEquals(capacity, StackLimits.forItem(16, capacity));
    }

    @ParameterizedTest
    @ValueSource(ints = {10, 25, 50, 75, 100, 125, 150})
    void nonStackableItemsRemainLimitedToOne(int capacity) {
        assertEquals(1, StackLimits.forItem(1, capacity));
    }

    @Test
    void vanillaSpecialSlotCanStillLimitStackablesToOne() {
        assertEquals(1, StackLimits.forItem(64, 1));
    }
}
