package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.backpack.BackpackItem;
import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import br.com.petrickfaria.stackpack.migration.LegacyItemData;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class CreativeSlotValidationMixin {
    @Shadow public ServerPlayer player;

    @Inject(method = "handleSetCreativeModeSlot", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
        target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V"), cancellable = true)
    private void stackpack$sanitizeCreativeInput(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo callback) {
        if (!player.hasInfiniteMaterials()) {
            return;
        }
        ItemStack incoming = packet.itemStack();
        int index = packet.slotNum();
        if (incoming.isEmpty()) {
            return;
        }
        if (incoming.getItem() instanceof BackpackItem) {
            EmergencyStorage.clearPayload(incoming);
            LegacyItemData.clearEmergencyTags(incoming);
        }
        if (index >= 1 && index <= 45) {
            Slot destination = player.inventoryMenu.getSlot(index);
            if (!destination.mayPlace(incoming)) {
                player.inventoryMenu.broadcastFullState();
                callback.cancel();
                return;
            }
            int allowed = destination.getMaxStackSize(incoming);
            if (incoming.getCount() > allowed) {
                incoming.setCount(allowed);
                player.inventoryMenu.setRemoteSlot(index, ItemStack.EMPTY);
            }
        } else if (index < 0 && incoming.getCount() > incoming.getMaxStackSize()) {
            incoming.setCount(incoming.getMaxStackSize());
        }
    }

    @Redirect(method = "handleSetCreativeModeSlot", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private int stackpack$creativePacketLimit(ItemStack stack, ServerboundSetCreativeModeSlotPacket packet) {
        int index = packet.slotNum();
        return index >= 1 && index <= 45
            ? player.inventoryMenu.getSlot(index).getMaxStackSize(stack) : stack.getMaxStackSize();
    }
}
