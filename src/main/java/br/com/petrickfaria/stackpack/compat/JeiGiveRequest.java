package br.com.petrickfaria.stackpack.compat;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackItem;
import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import br.com.petrickfaria.stackpack.migration.LegacyItemData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record JeiGiveRequest(ItemStack ingredient) implements CustomPacketPayload {
    public static final Type<JeiGiveRequest> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Stackpack.ID, "jei_give_stack"));
    public static final StreamCodec<RegistryFriendlyByteBuf, JeiGiveRequest> CODEC =
        ItemStack.STREAM_CODEC.map(JeiGiveRequest::new, JeiGiveRequest::ingredient);

    public static void register(RegisterPayloadHandlersEvent event) {
        if (!ModList.get().isLoaded("jei") || JeiCompatibility.supportsInstalled()) {
            event.registrar("1").optional().playToServer(TYPE, CODEC, JeiGiveRequest::handle);
        }
    }

    @Override
    public Type<JeiGiveRequest> type() {
        return TYPE;
    }

    private void handle(IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        if (ModList.get().isLoaded("jei")) {
            if (!JeiPermissions.canGive(player)) {
                return;
            }
        } else if (!player.isCreative()) {
            // JEI's client-only fallback also requires creative mode.
            return;
        }
        int given = give(player, ingredient);
        if (given > 0) {
            player.containerMenu.broadcastChanges();
            if (player.containerMenu != player.inventoryMenu) {
                player.inventoryMenu.broadcastChanges();
            }
            var soundPitch = ((player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F;
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, soundPitch);
            player.createCommandSourceStack().sendSuccess(() -> Component.translatable("commands.give.success.single",
                given, ingredient.getDisplayName(), player.getDisplayName()), true);
        }
    }

    public static int give(Player player, ItemStack ingredient) {
        if (ingredient.isEmpty() || ingredient.getCount() != 1 || !ingredient.isItemEnabled(player.level().enabledFeatures())) {
            return 0;
        }
        ItemStack template = ingredient.copy();
        if (template.getItem() instanceof BackpackItem) {
            EmergencyStorage.clearPayload(template);
            LegacyItemData.clearEmergencyTags(template);
        }
        var inventory = player.getInventory();
        int limit = template.isStackable() ? inventory.getMaxStackSize(template) : 1;
        int remaining = limit;
        while (remaining > 0) {
            int slot = inventory.getSlotWithRemainingSpace(template);
            if (slot < 0) {
                slot = inventory.getFreeSlot();
            }
            if (slot < 0) {
                break;
            }
            ItemStack current = inventory.getItem(slot);
            int inserted = Math.min(remaining, limit - current.getCount());
            if (current.isEmpty()) {
                inventory.setItem(slot, template.copyWithCount(inserted));
            } else {
                current.grow(inserted);
            }
            remaining -= inserted;
        }
        if (remaining < limit) {
            inventory.setChanged();
        }
        return limit - remaining;
    }
}
