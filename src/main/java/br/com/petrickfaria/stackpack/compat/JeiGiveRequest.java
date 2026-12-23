package br.com.petrickfaria.stackpack.compat;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackItem;
import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import br.com.petrickfaria.stackpack.migration.LegacyItemData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record JeiGiveRequest(int menuId, ItemStack ingredient) implements CustomPacketPayload {
    public static final Type<JeiGiveRequest> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Stackpack.ID, "jei_give_stack"));
    public static final StreamCodec<RegistryFriendlyByteBuf, JeiGiveRequest> CODEC =
        StreamCodec.composite(ByteBufCodecs.VAR_INT, JeiGiveRequest::menuId,
            ItemStack.STREAM_CODEC, JeiGiveRequest::ingredient, JeiGiveRequest::new);

    public static void register(RegisterPayloadHandlersEvent event) {
        if (!ModList.get().isLoaded("jei") || JeiCompatibility.supportsInstalled()) {
            event.registrar("2").optional().playToServer(TYPE, CODEC, JeiGiveRequest::handle);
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
        var menu = player.containerMenu;
        if (menu.containerId != menuId || !menu.stillValid(player)) {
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
            menu.broadcastChanges();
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
        var menu = player.containerMenu;
        ItemStack carried = menu.getCarried();
        if (!carried.isEmpty() && !ItemStack.isSameItemSameComponents(carried, template)) {
            return 0;
        }
        int limit = template.isStackable() ? player.getInventory().getMaxStackSize(template) : 1;
        int given = limit - carried.getCount();
        if (given > 0) {
            menu.setCarried(template.copyWithCount(limit));
        }
        return Math.max(0, given);
    }
}
