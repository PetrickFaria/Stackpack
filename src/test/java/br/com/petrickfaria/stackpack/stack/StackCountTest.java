package br.com.petrickfaria.stackpack.stack;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StackCountTest {
    @ParameterizedTest
    @ValueSource(ints = {1, 10, 25, 50, 64, 75, 100, 125, 127})
    void vanillaCountsRetainTheirByteRepresentation(int count) {
        assertEquals(count, StackCount.legacyCount(count));
        assertEquals(count, StackCount.fromTag((byte) count, 0));
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 129, 150, 200, 250})
    void largeCountsHaveReadableFallbackAndStoreExactValue(int count) {
        byte fallback = StackCount.legacyCount(count);
        assertEquals(Byte.MAX_VALUE, fallback);
        assertEquals(count, StackCount.fromTag(fallback, count));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 10, 25, 50, 64, 75, 100, 125, 127, 128, 150, 200, 250})
    void wireFormatSupportsAllRequiredCounts(int count) {
        assertEquals(count, StackCount.fromPacket((byte) count));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 251, 255})
    void invalidWireCountsAreRejected(int count) {
        assertThrows(IllegalArgumentException.class, () -> StackCount.fromPacket((byte) count));
    }

    @Test
    void staleExtendedCountCannotReplaceASmallerVanillaCount() {
        assertEquals(64, StackCount.fromTag((byte) 64, 150));
    }

    @Test
    void negativeCountCannotBeSaved() {
        assertThrows(IllegalArgumentException.class, () -> StackCount.legacyCount(-1));
    }
}
