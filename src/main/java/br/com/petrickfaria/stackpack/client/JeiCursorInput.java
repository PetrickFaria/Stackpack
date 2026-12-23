package br.com.petrickfaria.stackpack.client;

import br.com.petrickfaria.stackpack.compat.JeiGiveRequest;
import mezz.jei.common.input.UserInput;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class JeiCursorInput {
    private JeiCursorInput() {}

    public static boolean handles(UserInput input) {
        var connection = Minecraft.getInstance().getConnection();
        return input.getInputWithModifiers() instanceof MouseButtonEvent mouse
            && mouse.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && (mouse.modifiers() & GLFW.GLFW_MOD_SHIFT) != 0
            && connection != null && connection.hasChannel(JeiGiveRequest.TYPE);
    }

    public static void give(ItemStack ingredient) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null) {
            return;
        }
        ItemStack template = ingredient.copyWithCount(1);
        if (minecraft.screen instanceof CreativeModeInventoryScreen && player.isCreative()) {
            // The creative picker owns its cursor locally. Vanilla sends the resulting slot changes to the server.
            JeiGiveRequest.give(player, template);
        } else {
            ClientPacketDistributor.sendToServer(new JeiGiveRequest(player.containerMenu.containerId, template));
        }
    }
}
