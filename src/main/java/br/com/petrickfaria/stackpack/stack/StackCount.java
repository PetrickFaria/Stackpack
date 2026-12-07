package br.com.petrickfaria.stackpack.stack;

/** The additional count is stored on the serialized stack, outside the item's own tag. */
public final class StackCount {
    public static final String EXACT_COUNT = "StackpackCount";

    private StackCount() {}

    public static byte legacyCount(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Negative item count: " + count);
        }
        return (byte) Math.min(count, Byte.MAX_VALUE);
    }

    public static int fromTag(byte legacyCount, int exactCount) {
        return legacyCount == Byte.MAX_VALUE && exactCount > Byte.MAX_VALUE
            ? exactCount : legacyCount;
    }

    public static int fromPacket(int signedCount) {
        int count = Byte.toUnsignedInt((byte) signedCount);
        if (count < 1 || count > StackLimits.MAXIMUM) {
            throw new IllegalArgumentException("Invalid item count in packet: " + count);
        }
        return count;
    }
}
